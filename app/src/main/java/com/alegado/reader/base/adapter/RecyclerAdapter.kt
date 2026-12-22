package com.alegado.reader.base.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.alegado.reader.help.coroutine.Coroutine
import com.alegado.reader.utils.buildMainHandler
import com.alegado.reader.utils.withTimeoutOrNullAsync
import kotlinx.coroutines.ensureActive
import splitties.views.onLongClick
import java.util.Collections

/**
 * Created by Invincible on 2017/11/24.
 *
 * 通用的adapter 可添加header，footer，以及不同类型item
 */
@SuppressLint("DiffUtilEquals")
@Suppress("unused", "MemberVisibilityCanBePrivate")
abstract class RecyclerAdapter<ITEM, VB : ViewBinding>(protected val context: Context) :
    RecyclerView.Adapter<ItemViewHolder>() {

    val inflater: LayoutInflater = LayoutInflater.from(context)

    private val headerItems: MutableList<(parent: ViewGroup) -> ViewBinding> = mutableListOf()
    private val footerItems: MutableList<(parent: ViewGroup) -> ViewBinding> = mutableListOf()

    // 每个 Adapter 实例独占自己的 Handler，避免多个列表共用静态 Handler 时互相清除回调
    private val handler = buildMainHandler()

    private val items: MutableList<ITEM> = mutableListOf()

    private var itemClickListener: ((holder: ItemViewHolder, item: ITEM) -> Unit)? = null
    private var itemLongClickListener: ((holder: ItemViewHolder, item: ITEM) -> Boolean)? = null

    private var diffJob: Coroutine<*>? = null

    private var isResumed = false

    var itemAnimation: ItemAnimation? = null

    fun setOnItemClickListener(listener: (holder: ItemViewHolder, item: ITEM) -> Unit) {
        itemClickListener = listener
    }

    fun setOnItemLongClickListener(listener: (holder: ItemViewHolder, item: ITEM) -> Boolean) {
        itemLongClickListener = listener
    }

    fun bindToRecyclerView(recyclerView: RecyclerView) {
        recyclerView.adapter = this
    }

    @Synchronized
    fun addHeaderView(header: ((parent: ViewGroup) -> ViewBinding)) {
        kotlin.runCatching {
            val index = headerItems.size
            headerItems.add(header)
            notifyItemInserted(index)
        }
    }

    @Synchronized
    fun addFooterView(footer: ((parent: ViewGroup) -> ViewBinding)) {
        kotlin.runCatching {
            val index = getHeaderCount() + getActualItemCount() + footerItems.size
            footerItems.add(footer)
            notifyItemInserted(index)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    fun removeHeaderView(header: ((parent: ViewGroup) -> ViewBinding)) {
        kotlin.runCatching {
            val index = headerItems.indexOf(header)
            if (index >= 0) {
                headerItems.removeAt(index)
                // header 的 viewType 基于位置计算，移除后需要整体刷新以重建 viewType
                notifyDataSetChanged()
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    fun removeFooterView(footer: ((parent: ViewGroup) -> ViewBinding)) {
        kotlin.runCatching {
            val index = footerItems.indexOf(footer)
            if (index >= 0) {
                footerItems.removeAt(index)
                notifyDataSetChanged()
            }
        }
    }

    private var listVersion = 0L

    /**
     * 使尚未完成的异步 diff 结果失效，防止旧结果覆盖之后同步修改的数据。
     */
    private fun invalidatePendingDiff() {
        listVersion++
        diffJob?.cancel()
        diffJob = null
    }

    /**
     * 默认的差异比较：以 equals 判断同一性与内容。
     * 对 data class / 已实现 equals 的实体能获得增量刷新动画；未实现 equals 时退化为替换，结果仍正确。
     */
    private val defaultItemCallback = object : DiffUtil.ItemCallback<ITEM>() {
        override fun areItemsTheSame(oldItem: ITEM & Any, newItem: ITEM & Any): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: ITEM & Any, newItem: ITEM & Any): Boolean {
            // 同一实例可能被调用方原地修改，强制视为内容变化以触发重绑
            if (oldItem === newItem) return false
            return oldItem == newItem
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    private fun setItemsImmediate(items: List<ITEM>?) {
        kotlin.runCatching {
            if (this.items.isNotEmpty()) {
                this.items.clear()
            }
            if (items != null) {
                this.items.addAll(items)
            }
            notifyDataSetChanged()
            onCurrentListChanged()
        }
    }

    /**
     * 刷新列表：列表已附着且旧数据非空时自动走 DiffUtil 增量刷新，
     * 避免长列表整表重绘造成的闪烁与掉帧；首次加载/未附着时保持全量绑定。
     */
    @Synchronized
    fun setItems(items: List<ITEM>?) {
        if (!isResumed || this.items.isEmpty() || items.isNullOrEmpty()) {
            invalidatePendingDiff()
            setItemsImmediate(items)
            return
        }
        setItems(items, defaultItemCallback, skipDiff = true)
    }

    @Synchronized
    fun setItems(
        items: List<ITEM>?,
        itemCallback: DiffUtil.ItemCallback<ITEM>,
        skipDiff: Boolean = false
    ) {
        kotlin.runCatching {
            if (!isResumed) { //全量标记更新
                invalidatePendingDiff()
                setItemsImmediate(items)
                return@runCatching
            }
            val version = ++listVersion
            diffJob?.cancel()
            val oldItems = this.items.toList()
            val newItems = items?.toList() ?: emptyList()
            val itemsSize = newItems.size
            val headerCount = getHeaderCount()
            val footerCount = getFooterCount()
            val callback = object : DiffUtil.Callback() {
                override fun getOldListSize(): Int {
                    return oldItems.size + headerCount + footerCount
                }

                override fun getNewListSize(): Int {
                    return itemsSize + headerCount + footerCount
                }

                override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                    val oldItem = oldItems.getOrNull(oldItemPosition - headerCount)
                        ?: return oldItemPosition == newItemPosition
                    val newItem = newItems.getOrNull(newItemPosition - headerCount)
                        ?: return oldItemPosition == newItemPosition
                    return itemCallback.areItemsTheSame(oldItem, newItem)
                }

                override fun areContentsTheSame(
                    oldItemPosition: Int,
                    newItemPosition: Int
                ): Boolean {
                    val oldItem = oldItems.getOrNull(oldItemPosition - headerCount)
                        ?: return true
                    val newItem = newItems.getOrNull(newItemPosition - headerCount)
                        ?: return true
                    return itemCallback.areContentsTheSame(oldItem, newItem)
                }

                override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
                    val oldItem = oldItems.getOrNull(oldItemPosition - headerCount)
                        ?: return null
                    val newItem = newItems.getOrNull(newItemPosition - headerCount)
                        ?: return null
                    return itemCallback.getChangePayload(oldItem, newItem)
                }
            }
            diffJob = Coroutine.async {
                val diffResult = if (skipDiff) withTimeoutOrNullAsync(500L) {
                    DiffUtil.calculateDiff(callback, itemsSize < 2000)
                } else {
                    DiffUtil.calculateDiff(callback, itemsSize < 2000)
                }
                ensureActive()
                handler.post {
                    // 期间若有新的 setItems 调用，丢弃本次过期结果
                    if (version != listVersion) return@post
                    if (diffResult == null) {
                        setItemsImmediate(newItems)
                        return@post
                    }
                    if (this@RecyclerAdapter.items.isNotEmpty()) {
                        this@RecyclerAdapter.items.clear()
                    }
                    this@RecyclerAdapter.items.addAll(newItems)
                    diffResult.dispatchUpdatesTo(this@RecyclerAdapter)
                    onCurrentListChanged()
                }
            }
        }
    }

    @Synchronized
    fun setItem(position: Int, item: ITEM) {
        kotlin.runCatching {
            val oldSize = getActualItemCount()
            if (position in 0 until oldSize) {
                invalidatePendingDiff()
                this.items[position] = item
                notifyItemChanged(position + getHeaderCount())
            }
            onCurrentListChanged()
        }
    }

    @Synchronized
    fun addItem(item: ITEM) {
        kotlin.runCatching {
            val oldSize = getActualItemCount()
            invalidatePendingDiff()
            if (this.items.add(item)) {
                notifyItemInserted(oldSize + getHeaderCount())
            }
            onCurrentListChanged()
        }
    }

    @Synchronized
    fun addItems(position: Int, newItems: List<ITEM>) {
        kotlin.runCatching {
            invalidatePendingDiff()
            if (this.items.addAll(position, newItems)) {
                notifyItemRangeInserted(position + getHeaderCount(), newItems.size)
            }
            onCurrentListChanged()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    fun addItems(newItems: List<ITEM>) {
        kotlin.runCatching {
            val oldSize = getActualItemCount()
            invalidatePendingDiff()
            if (this.items.addAll(newItems)) {
                if (oldSize == 0 && getHeaderCount() == 0) {
                    notifyDataSetChanged()
                } else {
                    notifyItemRangeInserted(oldSize + getHeaderCount(), newItems.size)
                }
            }
            onCurrentListChanged()
        }
    }

    @Synchronized
    fun removeItem(position: Int) {
        kotlin.runCatching {
            if (position in 0 until getActualItemCount()) {
                invalidatePendingDiff()
                this.items.removeAt(position)
                notifyItemRemoved(position + getHeaderCount())
            }
            onCurrentListChanged()
        }
    }

    @Synchronized
    fun removeItem(item: ITEM) {
        kotlin.runCatching {
            val index = this.items.indexOf(item)
            if (index >= 0) {
                invalidatePendingDiff()
                this.items.removeAt(index)
                notifyItemRemoved(index + getHeaderCount())
            }
            onCurrentListChanged()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    fun removeItems(items: List<ITEM>) {
        kotlin.runCatching {
            invalidatePendingDiff()
            if (this.items.removeAll(items.toSet())) {
                notifyDataSetChanged()
                onCurrentListChanged()
            }
        }
    }

    @Synchronized
    fun swapItem(oldPosition: Int, newPosition: Int) {
        kotlin.runCatching {
            val size = getActualItemCount()
            if (oldPosition in 0 until size && newPosition in 0 until size) {
                invalidatePendingDiff()
                Collections.swap(this.items, oldPosition, newPosition)
                notifyItemMoved(oldPosition + getHeaderCount(), newPosition + getHeaderCount())
            }
            onCurrentListChanged()
        }
    }

    @Synchronized
    fun updateItem(item: ITEM) {
        kotlin.runCatching {
            val index = this.items.indexOf(item)
            if (index >= 0) {
                invalidatePendingDiff()
                this.items[index] = item
                notifyItemChanged(index + getHeaderCount())
                onCurrentListChanged()
            }
        }
    }

    @Synchronized
    fun updateItem(position: Int, payload: Any) {
        kotlin.runCatching {
            val size = getActualItemCount()
            if (position in 0 until size) {
                notifyItemChanged(position + getHeaderCount(), payload)
            }
        }
    }

    @Synchronized
    fun updateItems(fromPosition: Int, toPosition: Int, payloads: Any) {
        kotlin.runCatching {
            val size = getActualItemCount()
            if (fromPosition in 0 until size && toPosition in 0 until size) {
                notifyItemRangeChanged(
                    fromPosition + getHeaderCount(),
                    toPosition - fromPosition + 1,
                    payloads
                )
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Synchronized
    fun clearItems() {
        kotlin.runCatching {
            invalidatePendingDiff()
            this.items.clear()
            notifyDataSetChanged()
            onCurrentListChanged()
        }
    }

    fun isEmpty() = items.isEmpty()

    fun isNotEmpty() = items.isNotEmpty()

    /**
     * 除去header和footer
     */
    fun getActualItemCount() = items.size


    fun getHeaderCount() = headerItems.size


    fun getFooterCount() = footerItems.size

    fun getItem(position: Int): ITEM? = items.getOrNull(position)

    fun getItemByLayoutPosition(position: Int) = items.getOrNull(getActualPosition(position))

    fun getItems(): List<ITEM> = items.toList()

    protected open fun getItemViewType(item: ITEM, position: Int) = 0

    /**
     * grid 模式下使用
     */
    protected open fun getSpanSize(viewType: Int, position: Int) = 1

    final override fun getItemCount() = getActualItemCount() + getHeaderCount() + getFooterCount()

    final override fun getItemViewType(position: Int) = when {
        isHeader(position) -> TYPE_HEADER_VIEW + position
        isFooter(position) -> TYPE_FOOTER_VIEW + position - getActualItemCount() - getHeaderCount()
        else -> getItemByLayoutPosition(position)?.let {
            getItemViewType(it, getActualPosition(position))
        } ?: 0
    }

    open fun onCurrentListChanged() {

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = when {
        viewType < TYPE_HEADER_VIEW + getHeaderCount() -> {
            ItemViewHolder(headerItems[viewType - TYPE_HEADER_VIEW].invoke(parent))
        }

        viewType >= TYPE_FOOTER_VIEW -> {
            ItemViewHolder(footerItems[viewType - TYPE_FOOTER_VIEW].invoke(parent))
        }

        else -> {
            ItemViewHolder(getViewBinding(parent))
        }
    }

    protected abstract fun getViewBinding(parent: ViewGroup): VB

    final override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {}

    @Suppress("UNCHECKED_CAST")
    final override fun onBindViewHolder(
        holder: ItemViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (!isHeader(holder.layoutPosition) && !isFooter(holder.layoutPosition)) {
            registerListener(holder, (holder.binding as VB))
            registerItemListener(holder)
            getItemByLayoutPosition(holder.layoutPosition)?.let { item ->
                convert(holder, holder.binding, item, payloads)
            }
        }
    }

    private fun registerItemListener(holder: ItemViewHolder) {
        if (itemClickListener != null) {
            holder.itemView.setOnClickListener {
                getItemByLayoutPosition(holder.layoutPosition)?.let {
                    itemClickListener?.invoke(holder, it)
                }
            }
        }

        if (itemLongClickListener != null) {
            holder.itemView.onLongClick {
                getItemByLayoutPosition(holder.layoutPosition)?.let {
                    itemLongClickListener?.invoke(holder, it)
                }
            }
        }
    }

    override fun onViewAttachedToWindow(holder: ItemViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (!isHeader(holder.layoutPosition) && !isFooter(holder.layoutPosition)) {
            addAnimation(holder)
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        val manager = recyclerView.layoutManager
        if (manager is GridLayoutManager) {
            manager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return getSpanSize(getItemViewType(position), position)
                }
            }
        }
    }

    fun upResumed(isResumed: Boolean) {
        if (!isResumed) {
            invalidatePendingDiff()
            handler.removeCallbacksAndMessages(null)
        }
        this.isResumed = isResumed
    }

    private fun isHeader(position: Int) = position < getHeaderCount()

    private fun isFooter(position: Int) = position >= getActualItemCount() + getHeaderCount()

    private fun getActualPosition(position: Int) = position - getHeaderCount()

    private fun addAnimation(holder: ItemViewHolder) {
        itemAnimation?.let {
            if (it.itemAnimEnabled) {
                if (!it.itemAnimFirstOnly || holder.layoutPosition > it.itemAnimStartPosition) {
                    startAnimation(holder, it)
                    it.itemAnimStartPosition = holder.layoutPosition
                }
            }
        }
    }

    protected open fun startAnimation(holder: ItemViewHolder, item: ItemAnimation) {
        item.itemAnimation?.let {
            for (anim in it.getAnimators(holder.itemView)) {
                anim.setDuration(item.itemAnimDuration).start()
                anim.interpolator = item.itemAnimInterpolator
            }
        }
    }

    /**
     * 如果使用了事件回调,回调里不要直接使用item,会出现不更新的问题,
     * 使用getItem(holder.layoutPosition)来获取item
     */
    abstract fun convert(
        holder: ItemViewHolder,
        binding: VB,
        item: ITEM,
        payloads: MutableList<Any>
    )

    /**
     * 注册事件
     */
    abstract fun registerListener(holder: ItemViewHolder, binding: VB)

    companion object {
        private const val TYPE_HEADER_VIEW = Int.MIN_VALUE
        const val TYPE_FOOTER_VIEW = Int.MAX_VALUE - 999
    }

}




