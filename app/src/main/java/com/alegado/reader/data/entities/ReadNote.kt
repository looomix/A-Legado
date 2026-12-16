package com.alegado.reader.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 阅读想法/批注
 */
@Entity(tableName = "readNotes")
data class ReadNote(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0L,
    var bookName: String = "",
    var bookAuthor: String = "",
    var chapterIndex: Int = 0,
    var chapterTitle: String = "",
    var excerpt: String = "",
    var content: String = "",
    var createTime: Long = System.currentTimeMillis()
)
