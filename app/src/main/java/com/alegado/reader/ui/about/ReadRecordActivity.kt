package com.alegado.reader.ui.about

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import com.alegado.reader.R
import com.alegado.reader.base.BaseActivity
import com.alegado.reader.base.adapter.ItemViewHolder
import com.alegado.reader.base.adapter.RecyclerAdapter
import com.alegado.reader.data.appDb
import com.alegado.reader.constant.PreferKey
import com.alegado.reader.data.entities.ReadRecordShow
import com.alegado.reader.databinding.ActivityReadRecordBinding
import com.alegado.reader.databinding.ItemReadRecordBinding
import com.alegado.reader.help.config.AppConfig
import com.alegado.reader.help.config.LocalConfig
import com.alegado.reader.lib.dialogs.alert
import com.alegado.reader.lib.theme.primaryTextColor
import com.alegado.reader.ui.book.search.SearchActivity
import com.alegado.reader.utils.applyNavigationBarPadding
import com.alegado.reader.utils.applyTint
import com.alegado.reader.utils.cnCompare
import com.alegado.reader.utils.getInt
import com.alegado.reader.utils.getPrefInt
import com.alegado.reader.utils.putPrefInt
import com.alegado.reader.utils.putInt
import com.alegado.reader.utils.startActivityForBook
import com.alegado.reader.ui.widget.number.NumberPickerDialog
import com.alegado.reader.utils.viewbindingdelegate.viewBinding
import java.util.Calendar
import java.util.Date
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class ReadRecordActivity : BaseActivity<ActivityReadRecordBinding>() {

    private val adapter by lazy { RecordAdapter(this) }
    private var sortMode
        get() = LocalConfig.getInt("readRecordSort")
        set(value) {
            LocalConfig.putInt("readRecordSort", value)
        }
    private val searchView: SearchView by lazy {
        binding.titleBar.findViewById(R.id.search_view)
    }

    override val binding by viewBinding(ActivityReadRecordBinding::inflate)

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        initView()
        initStats()
        initAllTime()
        initData()
    }

    override fun onCompatCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.book_read_record, menu)
        return super.onCompatCreateOptionsMenu(menu)
    }

    override fun onMenuOpened(featureId: Int, menu: Menu): Boolean {
        menu.findItem(R.id.menu_enable_record)?.isChecked = AppConfig.enableReadRecord
        when (sortMode) {
            1 -> menu.findItem(R.id.menu_sort_read_long)?.isChecked = true
            2 -> menu.findItem(R.id.menu_sort_read_time)?.isChecked = true
            else -> menu.findItem(R.id.menu_sort_name)?.isChecked = true
        }
        return super.onMenuOpened(featureId, menu)
    }

    override fun onCompatOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_sort_name -> {
                sortMode = 0
                item.isChecked = true
                initData()
            }

            R.id.menu_sort_read_long -> {
                sortMode = 1
                item.isChecked = true
                initData()
            }

            R.id.menu_sort_read_time -> {
                sortMode = 2
                item.isChecked = true
                initData()
            }

            R.id.menu_enable_record -> {
                AppConfig.enableReadRecord = !item.isChecked
            }
        }
        return super.onCompatOptionsItemSelected(item)
    }

    private fun initView() {
        initSearchView()
        binding.tvBookName.setText(R.string.all_read_time)
        binding.tvRemove.setOnClickListener {
            alert(R.string.delete, R.string.sure_del) {
                yesButton {
                    appDb.readRecordDao.clear()
                    appDb.readDailyRecordDao.clear()
                    initData()
                    initStats()
                    initAllTime()
                }
                noButton()
            }
        }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.applyNavigationBarPadding()
    }

    private fun initSearchView() {
        searchView.applyTint(primaryTextColor)
        searchView.isSubmitButtonEnabled = true
        searchView.queryHint = getString(R.string.search)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                searchView.clearFocus()
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                initData(newText)
                return false
            }
        })
    }

    private fun initAllTime() {
        lifecycleScope.launch {
            val allTime = withContext(IO) {
                appDb.readRecordDao.allTime
            }
            binding.tvReadingTime.text = formatDuring(allTime)
        }
    }

    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private fun initStats() {
        binding.readStats.tvGoalEdit.setOnClickListener {
            val goal = getPrefInt(PreferKey.readingGoalMinutes, 30).coerceAtLeast(5)
            NumberPickerDialog(this)
                .setTitle(getString(R.string.reading_goal))
                .setMinValue(5)
                .setMaxValue(600)
                .setValue(goal)
                .show {
                    putPrefInt(PreferKey.readingGoalMinutes, it)
                    initStats()
                }
        }
        lifecycleScope.launch {
            val stats = withContext(IO) {
                val calendar = Calendar.getInstance()
                val today = dayFormat.format(calendar.time)
                calendar.add(Calendar.DAY_OF_YEAR, -6)
                val start = dayFormat.format(calendar.time)
                val weekRecords = appDb.readDailyRecordDao.getBetween(start, today)
                val dailyMap = weekRecords.groupBy { it.date }.mapValues { entry -> entry.value.sumOf { it.readTime } }
                val labels = ArrayList<String>()
                val values = ArrayList<Long>()
                val barCalendar = Calendar.getInstance()
                barCalendar.add(Calendar.DAY_OF_YEAR, -6)
                for (i in 0 until 7) {
                    val date = dayFormat.format(barCalendar.time)
                    labels.add(date.substring(5))
                    values.add(dailyMap[date] ?: 0L)
                    barCalendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                val allDays = appDb.readDailyRecordDao.all()
                    .groupBy { it.date }
                    .mapValues { entry -> entry.value.sumOf { it.readTime } }
                    .filterValues { it > 0 }
                    .keys
                var streak = 0
                val cursor = Calendar.getInstance()
                if (today !in allDays) {
                    cursor.add(Calendar.DAY_OF_YEAR, -1)
                }
                while (dayFormat.format(cursor.time) in allDays) {
                    streak++
                    cursor.add(Calendar.DAY_OF_YEAR, -1)
                }
                val todayTime = dailyMap[today] ?: 0L
                val topBooks = appDb.readRecordDao.allShow
                    .sortedByDescending { it.readTime }
                    .take(5)
                    .map { it.bookName to it.readTime }
                StatsData(todayTime, labels, values, allDays.size, streak, topBooks)
            }
            renderStats(stats)
        }
    }

    private data class StatsData(
        val todayTime: Long,
        val labels: List<String>,
        val values: List<Long>,
        val activeDays: Int,
        val streak: Int,
        val topBooks: List<Pair<String, Long>>
    )

    private fun renderStats(stats: StatsData) {
        val todayMinutes = (stats.todayTime / 60000L).toInt()
        val goal = getPrefInt(PreferKey.readingGoalMinutes, 30).coerceAtLeast(1)
        binding.readStats.tvTodayTime.text = getString(R.string.read_stats_today, formatDuring(stats.todayTime))
        binding.readStats.tvGoalProgress.text = getString(R.string.read_stats_goal_progress, todayMinutes, goal)
        binding.readStats.pbGoal.progress = ((todayMinutes * 100f / goal).toInt()).coerceIn(0, 100)
        binding.readStats.chartView.setData(stats.labels, stats.values)
        binding.readStats.tvStatsSummary.text = getString(R.string.read_stats_summary, stats.activeDays, stats.streak)
        val topText = buildString {
            append(getString(R.string.read_stats_top_books))
            stats.topBooks.forEachIndexed { index, pair ->
                append("\n")
                append(getString(R.string.read_stats_top_book_item, index + 1, pair.first, formatDuring(pair.second)))
            }
        }
        binding.readStats.tvTopBooks.text = topText
    }

    private fun initData(searchKey: String? = null) {
        lifecycleScope.launch {
            val readRecords = withContext(IO) {
                appDb.readRecordDao.search(searchKey ?: "").let { records ->
                    when (sortMode) {
                        1 -> records.sortedByDescending { it.readTime }
                        2 -> records.sortedByDescending { it.lastRead }
                        else -> records.sortedWith { o1, o2 ->
                            o1.bookName.cnCompare(o2.bookName)
                        }
                    }
                }
            }
            adapter.setItems(readRecords)
        }
    }

    inner class RecordAdapter(context: Context) :
        RecyclerAdapter<ReadRecordShow, ItemReadRecordBinding>(context) {

        private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        override fun getViewBinding(parent: ViewGroup): ItemReadRecordBinding {
            return ItemReadRecordBinding.inflate(inflater, parent, false)
        }

        override fun convert(
            holder: ItemViewHolder,
            binding: ItemReadRecordBinding,
            item: ReadRecordShow,
            payloads: MutableList<Any>,
        ) {
            binding.apply {
                tvBookName.text = item.bookName
                tvReadingTime.text = formatDuring(item.readTime)
                if (item.lastRead > 0) {
                    tvLastReadTime.text = dateFormat.format(item.lastRead)
                } else {
                    tvLastReadTime.text = ""
                }
            }
        }

        override fun registerListener(holder: ItemViewHolder, binding: ItemReadRecordBinding) {
            binding.apply {
                root.setOnClickListener {
                    val item = getItem(holder.layoutPosition) ?: return@setOnClickListener
                    lifecycleScope.launch {
                        val book = withContext(IO) {
                            appDb.bookDao.findByName(item.bookName).firstOrNull()
                        }
                        if (book == null) {
                            SearchActivity.start(this@ReadRecordActivity, item.bookName)
                        } else {
                            startActivityForBook(book)
                        }
                    }
                }
                tvRemove.setOnClickListener {
                    getItem(holder.layoutPosition)?.let { item ->
                        sureDelAlert(item)
                    }
                }
            }
        }

        private fun sureDelAlert(item: ReadRecordShow) {
            alert(R.string.delete) {
                setMessage(getString(R.string.sure_del_any, item.bookName))
                yesButton {
                    appDb.readRecordDao.deleteByName(item.bookName)
                    appDb.readDailyRecordDao.deleteByBook(item.bookName)
                    initData()
                    initStats()
                    initAllTime()
                }
                noButton()
            }
        }

    }

    fun formatDuring(mss: Long): String {
        val days = mss / (1000 * 60 * 60 * 24)
        val hours = mss % (1000 * 60 * 60 * 24) / (1000 * 60 * 60)
        val minutes = mss % (1000 * 60 * 60) / (1000 * 60)
        val seconds = mss % (1000 * 60) / 1000
        val d = if (days > 0) "${days}天" else ""
        val h = if (hours > 0) "${hours}小时" else ""
        val m = if (minutes > 0) "${minutes}分钟" else ""
        val s = if (seconds > 0) "${seconds}秒" else ""
        var time = "$d$h$m$s"
        if (time.isBlank()) {
            time = "0秒"
        }
        return time
    }

}