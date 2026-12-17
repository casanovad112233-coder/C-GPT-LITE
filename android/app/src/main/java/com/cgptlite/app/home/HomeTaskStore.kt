package com.cgptlite.app.home

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class HomeTask(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val isCompleted: Boolean
)

object HomeTaskValidation {
    const val MAX_TITLE_LENGTH = 200

    fun normalizeTitle(raw: String): String? {
        val title = raw.trim()
        return title.takeIf { it.isNotEmpty() && it.length <= MAX_TITLE_LENGTH }
    }
}

/**
 * Small, app-private persistence layer for the Home inbox.
 * All callers must invoke database operations off the main thread.
 */
class HomeTaskStore(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TASKS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL,
                $COLUMN_COMPLETED INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versioned migrations must preserve existing user data.
        // No schema migration is required for database version 1.
    }

    fun listTasks(): List<HomeTask> {
        val tasks = mutableListOf<HomeTask>()
        readableDatabase.query(
            TABLE_TASKS,
            arrayOf(COLUMN_ID, COLUMN_TITLE, COLUMN_CREATED_AT, COLUMN_COMPLETED),
            null,
            null,
            null,
            null,
            "$COLUMN_COMPLETED ASC, $COLUMN_CREATED_AT DESC, $COLUMN_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                tasks += HomeTask(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    createdAt = cursor.getLong(2),
                    isCompleted = cursor.getInt(3) == 1
                )
            }
        }
        return tasks
    }

    fun addTask(title: String): Long {
        val normalized = HomeTaskValidation.normalizeTitle(title)
            ?: throw IllegalArgumentException("Enter a task of 1–200 characters.")
        return writableDatabase.insertOrThrow(
            TABLE_TASKS,
            null,
            ContentValues().apply {
                put(COLUMN_TITLE, normalized)
                put(COLUMN_CREATED_AT, System.currentTimeMillis())
                put(COLUMN_COMPLETED, 0)
            }
        )
    }

    fun setCompleted(id: Long, completed: Boolean): Boolean {
        return writableDatabase.update(
            TABLE_TASKS,
            ContentValues().apply { put(COLUMN_COMPLETED, if (completed) 1 else 0) },
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        ) == 1
    }

    fun deleteTask(id: Long): Boolean {
        return writableDatabase.delete(TABLE_TASKS, "$COLUMN_ID = ?", arrayOf(id.toString())) == 1
    }

    companion object {
        private const val DATABASE_NAME = "cgpt_home.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_TASKS = "home_tasks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CREATED_AT = "created_at"
        private const val COLUMN_COMPLETED = "completed"
    }
}
