package com.cgptlite.app

import android.database.sqlite.SQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import com.cgptlite.app.data.LocalWorkspaceRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.io.File
import java.util.UUID

class LocalDatabaseMigrationTest {
    @Test
    fun exportSnapshotContainsTasksMissionsAndNotes() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "export-${UUID.randomUUID()}.db"
        val database = LocalWorkspaceDatabase(context, databaseName)
        try {
            val repository = LocalWorkspaceRepository(database)
            repository.addTask("Exported task")
            repository.addMission("Exported mission")
            repository.addNote("Exported note", "Exported note body")

            val snapshot = JSONObject(repository.exportSnapshot())
            assertEquals("cgpt-lite-local-workspace", snapshot.getString("format"))
            assertEquals(1, snapshot.getInt("schema_version"))
            assertEquals(1, snapshot.getJSONArray("tasks").length())
            assertEquals(1, snapshot.getJSONArray("research_missions").length())
            assertEquals(1, snapshot.getJSONArray("knowledge_notes").length())
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun upgradesVersionOneWithoutLosingExistingTasks() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "migration-${UUID.randomUUID()}.db"
        val databaseFile = context.getDatabasePath(databaseName)
        databaseFile.parentFile?.mkdirs()

        SQLiteDatabase.openOrCreateDatabase(databaseFile, null).use { legacy ->
            legacy.execSQL(
                """
                CREATE TABLE home_tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    completed INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            legacy.execSQL(
                "INSERT INTO home_tasks(title, created_at, completed) VALUES(?, ?, ?)",
                arrayOf("Keep this existing task", 123456789L, 0)
            )
            legacy.version = 1
        }

        val upgraded = LocalWorkspaceDatabase(context, databaseName)
        try {
            val tasks = upgraded.listTasks()
            assertEquals(1, tasks.size)
            assertEquals("Keep this existing task", tasks.single().title)

            upgraded.addMission("Migration verification")
            upgraded.addNote("Migration note", "New table is available after upgrade.")

            assertEquals("Migration verification", upgraded.listMissions().single().title)
            assertEquals("New table is available after upgrade.", upgraded.listNotes().single().body)
            assertTrue(databaseFile.exists())
        } finally {
            upgraded.close()
            context.deleteDatabase(databaseName)
        }
    }
}
