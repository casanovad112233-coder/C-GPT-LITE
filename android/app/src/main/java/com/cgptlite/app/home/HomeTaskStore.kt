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

data class ResearchMission(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val status: String
)

data class KnowledgeNote(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAt: Long
)

object HomeTaskValidation {
    const val MAX_TITLE_LENGTH = 200

    fun normalizeTitle(raw: String): String? {
        val title = raw.trim()
        return title.takeIf { it.isNotEmpty() && it.length <= MAX_TITLE_LENGTH }
    }
}

/**
 * Versioned, app-private SQLite persistence for the local workspace.
 * All callers must invoke database operations off the main thread.
 */
class HomeTaskStore(context: Context, databaseName: String = DATABASE_NAME) : SQLiteOpenHelper(
    context.applicationContext,
    databaseName,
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
        createMissionTable(db)
        createNoteTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Keep home_tasks intact; add new tables without rebuilding existing user data.
        if (oldVersion < 2) {
            createMissionTable(db)
            createNoteTable(db)
        }
    }

    private fun createMissionTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_MISSIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL DEFAULT 'PLANNED'
            )
            """.trimIndent()
        )
    }

    private fun createNoteTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_NOTES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_BODY TEXT NOT NULL,
                $COLUMN_UPDATED_AT INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    fun listMissions(): List<ResearchMission> {
        val result = mutableListOf<ResearchMission>()
        readableDatabase.query(
            TABLE_MISSIONS,
            arrayOf(COLUMN_ID, COLUMN_TITLE, COLUMN_CREATED_AT, COLUMN_STATUS),
            null, null, null, null,
            "$COLUMN_CREATED_AT DESC, $COLUMN_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) result += ResearchMission(
                cursor.getLong(0), cursor.getString(1), cursor.getLong(2), cursor.getString(3)
            )
        }
        return result
    }

    fun addMission(rawTitle: String): Long {
        val title = HomeTaskValidation.normalizeTitle(rawTitle)
            ?: throw IllegalArgumentException("Enter a mission of 1–200 characters.")
        return writableDatabase.insertOrThrow(
            TABLE_MISSIONS, null, ContentValues().apply {
                put(COLUMN_TITLE, title)
                put(COLUMN_CREATED_AT, System.currentTimeMillis())
                put(COLUMN_STATUS, "PLANNED")
            }
        )
    }

    fun deleteMission(id: Long): Boolean =
        writableDatabase.delete(TABLE_MISSIONS, "$COLUMN_ID = ?", arrayOf(id.toString())) == 1

    fun listNotes(): List<KnowledgeNote> {
        val result = mutableListOf<KnowledgeNote>()
        readableDatabase.query(
            TABLE_NOTES,
            arrayOf(COLUMN_ID, COLUMN_TITLE, COLUMN_BODY, COLUMN_UPDATED_AT),
            null, null, null, null,
            "$COLUMN_UPDATED_AT DESC, $COLUMN_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) result += KnowledgeNote(
                cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getLong(3)
            )
        }
        return result
    }

    fun addNote(rawTitle: String, rawBody: String): Long {
        val title = HomeTaskValidation.normalizeTitle(rawTitle)
            ?: throw IllegalArgumentException("Enter a note title of 1–200 characters.")
        val body = rawBody.trim()
        require(body.isNotEmpty() && body.length <= 20_000) {
            "Enter note content of 1–20,000 characters."
        }
        return writableDatabase.insertOrThrow(
            TABLE_NOTES, null, ContentValues().apply {
                put(COLUMN_TITLE, title)
                put(COLUMN_BODY, body)
                put(COLUMN_UPDATED_AT, System.currentTimeMillis())
            }
        )
    }

    fun deleteNote(id: Long): Boolean =
        writableDatabase.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(id.toString())) == 1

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
        private const val DATABASE_VERSION = 2
        private const val TABLE_TASKS = "home_tasks"
        private const val TABLE_MISSIONS = "research_missions"
        private const val TABLE_NOTES = "knowledge_notes"
        private const val COLUMN_STATUS = "status"
        private const val COLUMN_BODY = "body"
        private const val COLUMN_UPDATED_AT = "updated_at"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CREATED_AT = "created_at"
        private const val COLUMN_COMPLETED = "completed"
    }
}
