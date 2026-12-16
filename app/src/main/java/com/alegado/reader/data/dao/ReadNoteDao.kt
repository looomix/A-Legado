package com.alegado.reader.data.dao

import androidx.room.*
import com.alegado.reader.data.entities.ReadNote

@Dao
interface ReadNoteDao {

    @Query("select * from readNotes order by bookName collate localized, chapterIndex, createTime")
    fun all(): List<ReadNote>

    @Query("select * from readNotes where bookName = :bookName order by chapterIndex, createTime")
    fun getByBook(bookName: String): List<ReadNote>

    @Query("select * from readNotes where bookName = :bookName and chapterIndex = :chapterIndex order by createTime")
    fun getByChapter(bookName: String, chapterIndex: Int): List<ReadNote>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(note: ReadNote): Long

    @Update
    fun update(note: ReadNote)

    @Delete
    fun delete(note: ReadNote)

    @Query("delete from readNotes where bookName = :bookName")
    fun deleteByBook(bookName: String)
}
