package com.cgptlite.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.cgptlite.app.home.HomeTask
import com.cgptlite.app.home.HomeTaskValidation
import com.cgptlite.app.home.KnowledgeNote
import com.cgptlite.app.home.ResearchMission

/**
 * Versioned, app-private SQLite persistence for the local workspace.
 * The database filename remains cgpt_home.db to preserve existing user data.
 * All callers must use the repository boundary and perform I/O off the main thread.
 */
class LocalWorkspaceDatabase(context: Context, databaseName: String = DATABASE_NAME) : SQLiteOpenHelper(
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

    /**
     * Applies a previously validated backup in one SQLite transaction.
     * MERGE preserves existing rows and skips imported primary-key collisions.
     * REPLACE clears only these three workspace tables, then inserts the backup
     * with original IDs. Any exception rolls the transaction back.
     */
    internal fun restoreWorkspace(
        backup: com.cgptlite.app.data.ParsedWorkspaceBackup,
        replaceExisting: Boolean
    ): com.cgptlite.app.data.WorkspaceRestoreCounts {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (replaceExisting) {
                db.delete(TABLE_TASKS, null, null)
                db.delete(TABLE_MISSIONS, null, null)
                db.delete(TABLE_NOTES, null, null)
            }

            var addedTasks = 0
            var skippedTasks = 0
            backup.tasks.forEach { task ->
                val values = ContentValues().apply {
                    put(COLUMN_ID, task.id)
                    put(COLUMN_TITLE, task.title)
                    put(COLUMN_CREATED_AT, task.createdAt)
                    put(COLUMN_COMPLETED, if (task.completed) 1 else 0)
                }
                val inserted = if (replaceExisting) {
                    db.insertOrThrow(TABLE_TASKS, null, values)
                } else {
                    db.insertWithOnConflict(TABLE_TASKS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
                }
                if (inserted == -1L) skippedTasks++ else addedTasks++
            }

            var addedMissions = 0
            var skippedMissions = 0
            backup.missions.forEach { mission ->
                val values = ContentValues().apply {
                    put(COLUMN_ID, mission.id)
                    put(COLUMN_TITLE, mission.title)
                    put(COLUMN_CREATED_AT, mission.createdAt)
                    put(COLUMN_STATUS, mission.status)
                }
                val inserted = if (replaceExisting) {
                    db.insertOrThrow(TABLE_MISSIONS, null, values)
                } else {
                    db.insertWithOnConflict(TABLE_MISSIONS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
                }
                if (inserted == -1L) skippedMissions++ else addedMissions++
            }

            var addedNotes = 0
            var skippedNotes = 0
            backup.notes.forEach { note ->
                val values = ContentValues().apply {
                    put(COLUMN_ID, note.id)
                    put(COLUMN_TITLE, note.title)
                    put(COLUMN_BODY, note.body)
                    put(COLUMN_UPDATED_AT, note.updatedAt)
                }
                val inserted = if (replaceExisting) {
                    db.insertOrThrow(TABLE_NOTES, null, values)
                } else {
                    db.insertWithOnConflict(TABLE_NOTES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
                }
                if (inserted == -1L) skippedNotes++ else addedNotes++
            }

            db.setTransactionSuccessful()
            return com.cgptlite.app.data.WorkspaceRestoreCounts(
                addedTasks = addedTasks,
                addedMissions = addedMissions,
                addedNotes = addedNotes,
                skippedTasks = skippedTasks,
                skippedMissions = skippedMissions,
                skippedNotes = skippedNotes
            )
        } finally {
            db.endTransaction()
        }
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
