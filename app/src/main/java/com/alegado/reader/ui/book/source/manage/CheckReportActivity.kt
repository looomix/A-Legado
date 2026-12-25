package com.alegado.reader.ui.book.source.manage

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.alegado.reader.R
import com.alegado.reader.base.BaseActivity
import com.alegado.reader.databinding.ActivityCheckReportBinding
import com.alegado.reader.databinding.ItemCheckReportSourceBinding
import com.alegado.reader.lib.dialogs.alert
import com.alegado.reader.model.CheckSource
import com.alegado.reader.utils.dpToPx
import com.alegado.reader.utils.share
import com.alegado.reader.utils.toastOnUi
import com.alegado.reader.utils.viewbindingdelegate.viewBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import splitties.views.onClick
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 书源体检报告页:按失败原因筛选、批量停用/删除并可撤销,右上角导出报告
 */
class CheckReportActivity : BaseActivity<ActivityCheckReportBinding>() {

    override val binding by viewBinding(ActivityCheckReportBinding::inflate)

    private val allSources = ArrayList<CheckSource.CheckFailedSource>()
    private val removedUrls = LinkedHashSet<String>()
    private val selectedUrls = LinkedHashSet<String>()
    private var currentReason: String? = null
    private lateinit var adapter: ReportAdapter

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        allSources.addAll(CheckSource.lastReportSources())
        adapter = ReportAdapter()
        binding.recyclerView.adapter = adapter
        binding.tvSelectAll.onClick { toggleSelectAll() }
        binding.tvDisable.onClick { disableSelected() }
        binding.tvDelete.onClick { deleteSelected() }
        refreshAll()
    }

    override fun onCompatCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.check_report, menu)
        return super.onCompatCreateOptionsMenu(menu)
    }

    override fun onCompatOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_export -> exportReport()
            else -> return super.onCompatOptionsItemSelected(item)
        }
        return true
    }

    private fun remainingSources(): List<CheckSource.CheckFailedSource> =
        allSources.filterNot { it.bookSourceUrl in removedUrls }

    private fun visibleSources(): List<CheckSource.CheckFailedSource> {
        val remaining = remainingSources()
        val reason = currentReason ?: return remaining
        return remaining.filter { it.reason == reason }
    }

    private fun refreshAll() {
        val remaining = remainingSources()
        if (currentReason != null && remaining.none { it.reason == currentReason }) {
            currentReason = null
        }
        binding.tvSummary.text = getString(
            R.string.check_report_summary_total,
            remaining.size,
            CheckSource.buildReport(remaining).size
        )
        buildFilters(remaining)
        refreshList()
    }

    private fun buildFilters(remaining: List<CheckSource.CheckFailedSource>) {
        val container = binding.filterContainer
        container.removeAllViews()
        addFilterView(container, getString(R.string.check_report_filter_all, remaining.size), currentReason == null) {
            currentReason = null
            refreshAll()
        }
        CheckSource.buildReport(remaining).forEach { (reason, count) ->
            addFilterView(container, "$reason ($count)", currentReason == reason) {
                currentReason = reason
                refreshAll()
            }
        }
    }

    private fun addFilterView(
        container: LinearLayout,
        label: String,
        selected: Boolean,
        onClick: () -> Unit
    ) {
        val context = this
        val tv = TextView(context).apply {
            text = label
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(12.dpToPx(), 8.dpToPx(), 12.dpToPx(), 8.dpToPx())
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (selected) R.color.accent else R.color.secondaryText
                )
            )
            paint.isFakeBoldText = selected
            setBackgroundResource(android.R.drawable.list_selector_background)
            setOnClickListener { onClick() }
        }
        container.addView(
            tv,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 4.dpToPx() }
        )
    }

    private fun refreshList() {
        val visible = visibleSources()
        //清理已不在列表中的选中项
        val visibleUrls = visible.map { it.bookSourceUrl }.toSet()
        selectedUrls.retainAll(visibleUrls)
        adapter.submit(visible)
        binding.tvEmpty.visibility = if (visible.isEmpty()) View.VISIBLE else View.GONE
        updateBottomBar(visible)
    }

    private fun updateBottomBar(visible: List<CheckSource.CheckFailedSource>) {
        val hasData = remainingSources().isNotEmpty()
        binding.bottomBar.visibility = if (hasData) View.VISIBLE else View.GONE
        if (!hasData) return
        val allSelected = visible.isNotEmpty() && visible.all { it.bookSourceUrl in selectedUrls }
        binding.tvSelectAll.text =
            getString(if (allSelected) R.string.check_report_unselect_all else R.string.check_report_select_all)
        val hasSelection = selectedUrls.isNotEmpty()
        listOf(binding.tvDisable, binding.tvDelete).forEach {
            it.isEnabled = hasSelection
            it.alpha = if (hasSelection) 1f else 0.4f
        }
    }

    private fun toggleSelect(url: String) {
        if (!selectedUrls.remove(url)) {
            selectedUrls.add(url)
        }
        adapter.notifyDataSetChanged()
        updateBottomBar(visibleSources())
    }

    private fun toggleSelectAll() {
        val visible = visibleSources()
        if (visible.isEmpty()) return
        if (visible.all { it.bookSourceUrl in selectedUrls }) {
            selectedUrls.removeAll(visible.map { it.bookSourceUrl }.toSet())
        } else {
            visible.forEach { selectedUrls.add(it.bookSourceUrl) }
        }
        adapter.notifyDataSetChanged()
        updateBottomBar(visible)
    }

    private fun disableSelected() {
        if (selectedUrls.isEmpty()) {
            toastOnUi(getString(R.string.check_report_select_first))
            return
        }
        val urls = selectedUrls.toList()
        lifecycleScope.launch {
            val count = CheckSource.disableFailedSources(urls)
            if (count <= 0) {
                toastOnUi(getString(R.string.check_report_nothing_processed))
                return@launch
            }
            markProcessed(urls)
            showActionResult(
                message = getString(R.string.check_failed_disabled, count),
                undo = { CheckSource.undoDisable() },
                restoreUrls = urls
            )
        }
    }

    private fun deleteSelected() {
        if (selectedUrls.isEmpty()) {
            toastOnUi(getString(R.string.check_report_select_first))
            return
        }
        val urls = selectedUrls.toList()
        //删除书源不可恢复(仅本次会话内可撤销),先二次确认
        alert(
            title = getString(R.string.check_report_delete_confirm_title),
            message = getString(R.string.check_report_delete_confirm_message, urls.size)
        ) {
            positiveButton(R.string.delete) {
                doDeleteSelected(urls)
            }
            negativeButton(R.string.cancel)
        }
    }

    private fun doDeleteSelected(urls: List<String>) {
        lifecycleScope.launch {
            val deleted = CheckSource.deleteFailedSources(urls)
            if (deleted.isEmpty()) {
                toastOnUi(getString(R.string.check_report_nothing_processed))
                return@launch
            }
            val deletedUrls = deleted.map { it.bookSourceUrl }
            markProcessed(deletedUrls)
            showActionResult(
                message = getString(R.string.check_failed_deleted, deleted.size),
                undo = { CheckSource.undoDelete() },
                restoreUrls = deletedUrls
            )
        }
    }

    private fun markProcessed(urls: Collection<String>) {
        removedUrls.addAll(urls)
        selectedUrls.removeAll(urls.toSet())
        CheckSource.removeFromLastReport(urls)
        refreshAll()
    }

    private fun showActionResult(
        message: String,
        undo: suspend () -> Int,
        restoreUrls: List<String>
    ) {
        //只保留可撤销的 Snackbar，避免 toast 与 Snackbar 重复提示
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction(R.string.check_failed_undo) {
                lifecycleScope.launch {
                    val undoCount = undo()
                    removedUrls.removeAll(restoreUrls.toSet())
                    refreshAll()
                    toastOnUi(getString(R.string.check_failed_undo_done, undoCount))
                }
            }.show()
    }

    private fun exportReport() {
        val failed = remainingSources()
        if (failed.isEmpty()) {
            toastOnUi(getString(R.string.check_report_empty))
            return
        }
        val text = CheckSource.buildReportText(failed)
        alert(
            title = getString(R.string.check_report_title),
            message = text
        ) {
            positiveButton(R.string.check_report_copy) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("check_report", text))
                toastOnUi(getString(R.string.check_report_copied))
            }
            neutralButton(R.string.check_report_save) {
                shareReport(failed)
            }
            negativeButton(R.string.close)
        }
    }

    private fun shareReport(failed: List<CheckSource.CheckFailedSource>) {
        lifecycleScope.launch {
            runCatching {
                val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(Date())
                val dir = File(externalCacheDir ?: cacheDir, "check-report").apply { mkdirs() }
                val jsonFile = File(dir, "check-report-$stamp.json")
                jsonFile.writeText(CheckSource.buildReportJson(failed))
                val txtFile = File(dir, "check-report-$stamp.txt")
                txtFile.writeText(CheckSource.buildReportText(failed))
                jsonFile
            }.onSuccess { file ->
                toastOnUi(getString(R.string.check_report_saved, file.name))
                share(file)
            }.onFailure {
                toastOnUi(it.localizedMessage ?: "save report error")
            }
        }
    }

    private inner class ReportAdapter :
        RecyclerView.Adapter<ReportAdapter.VH>() {

        private val items = ArrayList<CheckSource.CheckFailedSource>()

        fun submit(list: List<CheckSource.CheckFailedSource>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int = items.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val inflater = android.view.LayoutInflater.from(parent.context)
            val binding = ItemCheckReportSourceBinding.inflate(inflater, parent, false)
            return VH(binding)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val source = items[position]
            holder.binding.run {
                tvName.text = source.bookSourceName.ifBlank { source.bookSourceUrl }
                tvReason.text = source.reason
                tvUrl.text = source.bookSourceUrl
                cbSelect.isChecked = source.bookSourceUrl in selectedUrls
                root.setOnClickListener { toggleSelect(source.bookSourceUrl) }
            }
        }

        inner class VH(val binding: ItemCheckReportSourceBinding) :
            RecyclerView.ViewHolder(binding.root)
    }

}