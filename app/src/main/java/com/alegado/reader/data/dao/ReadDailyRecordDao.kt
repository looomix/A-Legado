package com.alegado.reader.data.dao

import androidx.room.*
import com.alegado.reader.data.entities.ReadDailyRecord

@Dao
interface ReadDailyRecordDao {

    @Query("select * from readDailyRecords where date >= :startDate and date <= :endDate")
    fun getBetween(startDate: String, endDate: String): List<ReadDailyRecord>

    @Query("select * from readDailyRecords where date = :date")
    fun getByDate(date: String): List<ReadDailyRecord>

    @Query("select * from readDailyRecords order by date")
    fun all(): List<ReadDailyRecord>

    @Query("select readTime from readDailyRecords where date = :date and bookName = :bookName")
    fun getTime(date: String, bookName: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(record: ReadDailyRecord)

    @Query("delete from readDailyRecords")
    fun clear()

    @Query("delete from readDailyRecords where bookName = :bookName")
    fun deleteByBook(bookName: String)

    @Transaction
    fun addTime(date: String, bookName: String, delta: Long) {
        if (delta <= 0) return
        val old = getTime(date, bookName) ?: 0L
        insert(ReadDailyRecord(date, bookName, old + delta))
    }
}
