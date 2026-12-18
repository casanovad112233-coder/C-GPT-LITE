package com.cgptlite.app

import androidx.test.platform.app.InstrumentationRegistry
import com.cgptlite.app.data.LocalWorkspaceRepository
import com.cgptlite.app.data.WorkspaceBackupCodec
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.UUID

class WorkspaceBackupRestoreTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun mergePreservesExistingRowsAndSkipsPrimaryKeyConflicts() = runBlocking {
        val databaseName = "merge-${UUID.randomUUID()}.db"
        val backupDirectory = File(context.cacheDir, "merge-backup-${UUID.randomUUID()}")
        val database = LocalWorkspaceDatabase(context, databaseName)
        try {
            val repository = LocalWorkspaceRepository(database, backupDirectory)
            repository.addTask("Keep existing task")

            val result = repository.restoreSnapshot(
                backupJson(
                    tasks = JSONArray()
                        .put(task(1, "Imported ID collision"))
                        .put(task(2, "New imported task")),
                    missions = JSONArray().put(mission(3, "Imported mission")),
                    notes = JSONArray().put(note(4, "Imported note", "Backup body"))
                ),
                replaceExisting = false
            )

            assertEquals(1, result.addedTasks)
            assertEquals(1, result.skippedTasks)
            assertEquals(1, result.addedMissions)
            assertEquals(1, result.addedNotes)
            assertEquals("Keep existing task", database.listTasks().first { it.id == 1L }.title)
            assertEquals("New imported task", database.listTasks().first { it.id == 2L }.title)
            assertEquals("Imported mission", database.listMissions().single().title)
            assertEquals("Backup body", database.listNotes().single().body)
            assertTrue(File(backupDirectory, result.safetyBackupFileName).isFile)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
            backupDirectory.deleteRecursively()
        }
    }

    @Test
    fun replaceCreatesInternalSafetyBackupAndRestoresOriginalIds() = runBlocking {
        val databaseName = "replace-${UUID.randomUUID()}.db"
        val backupDirectory = File(context.cacheDir, "replace-backup-${UUID.randomUUID()}")
        val database = LocalWorkspaceDatabase(context, databaseName)
        try {
            val repository = LocalWorkspaceRepository(database, backupDirectory)
            repository.addTask("Existing task to protect")
            repository.addMission("Existing mission")
            repository.addNote("Existing note", "Existing body")

            val result = repository.restoreSnapshot(
                backupJson(
                    tasks = JSONArray().put(task(42, "Restored task")),
                    missions = JSONArray().put(mission(43, "Restored mission")),
                    notes = JSONArray().put(note(44, "Restored note", "Restored body"))
                ),
                replaceExisting = true
            )

            assertTrue(result.replacedExistingData)
            assertEquals(1, result.addedTasks)
            assertEquals(1, result.addedMissions)
            assertEquals(1, result.addedNotes)
            assertEquals(listOf(42L), database.listTasks().map { it.id })
            assertEquals("Restored task", database.listTasks().single().title)
            assertEquals(listOf(43L), database.listMissions().map { it.id })
            assertEquals(listOf(44L), database.listNotes().map { it.id })

            val safetyCopy = File(backupDirectory, result.safetyBackupFileName)
            assertTrue(safetyCopy.isFile)
            assertTrue(safetyCopy.readText().contains("Existing task to protect"))
            assertTrue(safetyCopy.readText().contains("Existing note"))
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
            backupDirectory.deleteRecursively()
        }
    }

    @Test
    fun invalidBackupIsRejectedBeforeDatabaseOrSafetyBackupChanges() = runBlocking {
        val databaseName = "invalid-${UUID.randomUUID()}.db"
        val backupDirectory = File(context.cacheDir, "invalid-backup-${UUID.randomUUID()}")
        val database = LocalWorkspaceDatabase(context, databaseName)
        try {
            val repository = LocalWorkspaceRepository(database, backupDirectory)
            repository.addTask("Must remain unchanged")

            val invalid = backupJson(
                tasks = JSONArray().put(task(7, "Imported task")),
                schemaVersion = 99
            )
            val error = runCatching {
                repository.restoreSnapshot(invalid, replaceExisting = true)
            }.exceptionOrNull()

            assertTrue(error is IllegalArgumentException)
            assertEquals(listOf("Must remain unchanged"), database.listTasks().map { it.title })
            assertFalse(backupDirectory.exists())
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
            backupDirectory.deleteRecursively()
        }
    }

    @Test
    fun replaceRollsBackWhenDatabaseRejectsAnImportedRow() = runBlocking {
        val databaseName = "rollback-${UUID.randomUUID()}.db"
        val backupDirectory = File(context.cacheDir, "rollback-backup-${UUID.randomUUID()}")
        val database = LocalWorkspaceDatabase(context, databaseName)
        try {
            val repository = LocalWorkspaceRepository(database, backupDirectory)
            repository.addTask("Existing row must survive rollback")
            database.writableDatabase.execSQL(
                """
                CREATE TRIGGER reject_restore_task
                BEFORE INSERT ON home_tasks
                BEGIN
                    SELECT RAISE(ABORT, 'forced restore failure');
                END
                """.trimIndent()
            )

            val error = runCatching {
                repository.restoreSnapshot(
                    backupJson(tasks = JSONArray().put(task(42, "Imported row"))),
                    replaceExisting = true
                )
            }.exceptionOrNull()

            assertTrue(error != null)
            assertEquals(
                listOf("Existing row must survive rollback"),
                database.listTasks().map { it.title }
            )
            assertTrue(backupDirectory.listFiles()?.any { it.name.endsWith(".json") } == true)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
            backupDirectory.deleteRecursively()
        }
    }

    @Test
    fun backupParserRejectsDuplicateIdsAndOversizedFiles() {
        val duplicate = backupJson(
            tasks = JSONArray()
                .put(task(1, "First"))
                .put(task(1, "Duplicate"))
        )
        assertTrue(runCatching { WorkspaceBackupCodec.preview(duplicate) }.isFailure)

        val oversized = " ".repeat(WorkspaceBackupCodec.MAX_BACKUP_BYTES + 1)
        assertTrue(runCatching { WorkspaceBackupCodec.preview(oversized) }.isFailure)
    }

    private fun backupJson(
        tasks: JSONArray = JSONArray(),
        missions: JSONArray = JSONArray(),
        notes: JSONArray = JSONArray(),
        schemaVersion: Int = 1
    ): String = JSONObject()
        .put("format", "cgpt-lite-local-workspace")
        .put("schema_version", schemaVersion)
        .put("exported_at_epoch_ms", 123456789L)
        .put("tasks", tasks)
        .put("research_missions", missions)
        .put("knowledge_notes", notes)
        .toString()

    private fun task(id: Long, title: String): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("created_at", 123456789L)
        .put("completed", false)

    private fun mission(id: Long, title: String): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("created_at", 123456789L)
        .put("status", "PLANNED")

    private fun note(id: Long, title: String, body: String): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("body", body)
        .put("updated_at", 123456789L)
}
