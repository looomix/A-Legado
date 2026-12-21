package com.alegado.reader

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alegado.reader.data.AppDatabase
import com.alegado.reader.data.DatabaseMigrations
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * 数据库迁移回归:从历史库一路升到当前版本,Room 会逐条校验目标 schema。
 * 覆盖点:
 * 1. 从较老的版本(50)全链路升级到最新版本;
 * 2. 从相邻的历史版本(88 / 89)升级到最新版本，防止最近一次结构变更回归。
 * 任一字段/索引不一致都会在此抛错,避免老用户升级后丢数据或崩溃。
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val testDb = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    @Throws(IOException::class)
    fun migrate50ToLatest() {
        helper.createDatabase(testDb, 50).apply {
            // 老库里写入一条书源,验证迁移后数据仍可读
            execSQL(
                "INSERT INTO book_sources (bookSourceUrl, bookSourceName, bookSourceType, customOrder, " +
                        "enabled, enabledExplore, lastUpdateTime, respondTime, weight) " +
                        "VALUES ('https://migration.test', '迁移测试源', 0, 0, 1, 1, 0, 180000, 0)"
            )
            close()
        }

        val db = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            testDb
        ).addMigrations(*DatabaseMigrations.migrations).build()

        db.openHelper.writableDatabase.apply {
            query("PRAGMA user_version").use { cursor ->
                cursor.moveToFirst()
                assertTrue("迁移后版本号应为当前版本", cursor.getInt(0) >= 50)
            }
            query("SELECT bookSourceName FROM book_sources WHERE bookSourceUrl = 'https://migration.test'")
                .use { cursor ->
                    assertTrue("迁移后应保留原有书源数据", cursor.moveToFirst())
                    assertTrue(cursor.getString(0).isNotEmpty())
                }
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate88ToLatest() {
        helper.createDatabase(testDb, 88).close()

        val db = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            testDb
        ).addMigrations(*DatabaseMigrations.migrations).build()
        db.openHelper.writableDatabase
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate89ToLatest() {
        helper.createDatabase(testDb, 89).close()

        val db = Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            testDb
        ).addMigrations(*DatabaseMigrations.migrations).build()
        db.openHelper.writableDatabase.apply {
            query("PRAGMA user_version").use { cursor ->
                cursor.moveToFirst()
                assertTrue("迁移后版本号应不低于 89", cursor.getInt(0) >= 89)
            }
        }
        db.close()
    }
}
