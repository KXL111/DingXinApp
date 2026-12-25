package com.dingxin.streak.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.dingxin.streak.data.model.DayRecord
import com.dingxin.streak.data.model.DayStatus
import com.dingxin.streak.data.model.Habit
import java.time.LocalDate

class DingXinDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_HABITS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                subtitle TEXT NOT NULL,
                icon_key TEXT NOT NULL,
                color_key TEXT NOT NULL,
                start_epoch_day INTEGER NOT NULL,
                created_at_millis INTEGER NOT NULL,
                sort_order INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_DAY_RECORDS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                habit_id INTEGER NOT NULL,
                epoch_day INTEGER NOT NULL,
                status TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                updated_at_millis INTEGER NOT NULL,
                UNIQUE(habit_id, epoch_day),
                FOREIGN KEY(habit_id) REFERENCES $TABLE_HABITS(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        val today = LocalDate.now().toEpochDay()
        val now = System.currentTimeMillis()
        seedHabit(
            db = db,
            name = "晚间戒零食外卖",
            subtitle = "20:00 后禁食，不点外卖",
            iconKey = "moon",
            colorKey = "glacier",
            startEpochDay = today,
            createdAtMillis = now,
            sortOrder = 0
        )
        seedHabit(
            db = db,
            name = "清心戒欲",
            subtitle = "守住清明，克制冲动",
            iconKey = "leaf",
            colorKey = "slate",
            startEpochDay = today,
            createdAtMillis = now + 1L,
            sortOrder = 1
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS urge_logs")
            db.execSQL("UPDATE $TABLE_HABITS SET color_key = 'glacier' WHERE color_key = 'teal'")
            db.execSQL("UPDATE $TABLE_HABITS SET color_key = 'slate' WHERE color_key = 'indigo'")
            db.execSQL("UPDATE $TABLE_HABITS SET color_key = 'pine' WHERE color_key = 'emerald'")
            db.execSQL("UPDATE $TABLE_HABITS SET color_key = 'ash' WHERE color_key = 'amber'")
        }
    }

    private fun seedHabit(
        db: SQLiteDatabase,
        name: String,
        subtitle: String,
        iconKey: String,
        colorKey: String,
        startEpochDay: Long,
        createdAtMillis: Long,
        sortOrder: Int
    ) {
        val values = ContentValues().apply {
            put("name", name)
            put("subtitle", subtitle)
            put("icon_key", iconKey)
            put("color_key", colorKey)
            put("start_epoch_day", startEpochDay)
            put("created_at_millis", createdAtMillis)
            put("sort_order", sortOrder)
        }
        db.insert(TABLE_HABITS, null, values)
    }

    fun getAllHabits(): List<Habit> {
        val result = ArrayList<Habit>()
        readableDatabase.rawQuery(
            "SELECT id, name, subtitle, icon_key, color_key, start_epoch_day, created_at_millis, sort_order FROM $TABLE_HABITS ORDER BY sort_order ASC, id ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Habit(
                        id = cursor.getLong(0),
                        name = cursor.getString(1),
                        subtitle = cursor.getString(2),
                        iconKey = cursor.getString(3),
                        colorKey = cursor.getString(4),
                        startEpochDay = cursor.getLong(5),
                        createdAtMillis = cursor.getLong(6),
                        sortOrder = cursor.getInt(7)
                    )
                )
            }
        }
        return result
    }

    fun getDayRecords(habitId: Long? = null): List<DayRecord> {
        val result = ArrayList<DayRecord>()
        val filter = if (habitId == null) "" else " WHERE habit_id = ?"
        readableDatabase.rawQuery(
            "SELECT habit_id, epoch_day, status, note, updated_at_millis FROM $TABLE_DAY_RECORDS$filter ORDER BY epoch_day DESC",
            habitId?.let { arrayOf(it.toString()) }
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    DayRecord(
                        habitId = cursor.getLong(0),
                        epochDay = cursor.getLong(1),
                        status = DayStatus.fromDb(cursor.getString(2)),
                        note = cursor.getString(3),
                        updatedAtMillis = cursor.getLong(4)
                    )
                )
            }
        }
        return result
    }

    fun upsertDayRecord(
        habitId: Long,
        epochDay: Long,
        status: DayStatus,
        note: String
    ) {
        val values = ContentValues().apply {
            put("habit_id", habitId)
            put("epoch_day", epochDay)
            put("status", status.name)
            put("note", note.trim())
            put("updated_at_millis", System.currentTimeMillis())
        }
        writableDatabase.replaceOrThrow(TABLE_DAY_RECORDS, null, values)
    }

    fun deleteDayRecord(habitId: Long, epochDay: Long) {
        writableDatabase.delete(
            TABLE_DAY_RECORDS,
            "habit_id = ? AND epoch_day = ?",
            arrayOf(habitId.toString(), epochDay.toString())
        )
    }

    fun insertHabit(
        name: String,
        subtitle: String,
        iconKey: String,
        colorKey: String,
        startEpochDay: Long
    ): Long {
        val nextSortOrder = readableDatabase.rawQuery(
            "SELECT COALESCE(MAX(sort_order), -1) + 1 FROM $TABLE_HABITS",
            null
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
        val values = ContentValues().apply {
            put("name", name.trim())
            put("subtitle", subtitle.trim())
            put("icon_key", iconKey)
            put("color_key", colorKey)
            put("start_epoch_day", startEpochDay)
            put("created_at_millis", System.currentTimeMillis())
            put("sort_order", nextSortOrder)
        }
        return writableDatabase.insertOrThrow(TABLE_HABITS, null, values)
    }

    fun updateHabit(
        id: Long,
        name: String,
        subtitle: String,
        iconKey: String,
        colorKey: String,
        startEpochDay: Long
    ) {
        val values = ContentValues().apply {
            put("name", name.trim())
            put("subtitle", subtitle.trim())
            put("icon_key", iconKey)
            put("color_key", colorKey)
            put("start_epoch_day", startEpochDay)
        }
        writableDatabase.update(TABLE_HABITS, values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteHabit(habitId: Long) {
        writableDatabase.delete(TABLE_HABITS, "id = ?", arrayOf(habitId.toString()))
    }

    companion object {
        private const val DB_NAME = "dingxin.db"
        private const val DB_VERSION = 2
        private const val TABLE_HABITS = "habits"
        private const val TABLE_DAY_RECORDS = "day_records"
    }
}
