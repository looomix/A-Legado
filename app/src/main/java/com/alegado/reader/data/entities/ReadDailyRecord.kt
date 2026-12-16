package com.alegado.reader.data.entities

import androidx.room.Entity

/**
 * 按天统计的阅读时长(用于日/周/月柱状图、连续阅读天数与每日目标)
 */
@Entity(tableName = "readDailyRecords", primaryKeys = ["date", "bookName"])
data class ReadDailyRecord(
    var date: String = "",
    var bookName: String = "",
    var readTime: Long = 0L
)
