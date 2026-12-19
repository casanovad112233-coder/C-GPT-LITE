package com.cgptlite.app.data

import com.cgptlite.app.home.HomeTask
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import com.cgptlite.app.home.KnowledgeNote
import com.cgptlite.app.home.ResearchMission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single boundary for durable, device-local workspace data.
 * Implementations must preserve existing records during schema upgrades.
 */
interface WorkspaceRepository {
    suspend fun tasks(): List<HomeTask>
    suspend fun addTask(title: String)
    suspend fun setTaskCompleted(id: Long, completed: Boolean)
    suspend fun deleteTask(id: Long)

    suspend fun missions(): List<ResearchMission>
    suspend fun addMission(title: String)
    suspend fun deleteMission(id: Long)

    suspend fun notes(): List<KnowledgeNote>
    suspend fun addNote(title: String, body: String)
    suspend fun deleteNote(id: Long)
    suspend fun exportSnapshot(): String
    fun previewSnapshot(snapshot: String): WorkspaceBackupPreview
    suspend fun restoreSnapshot(snapshot: String, replaceExisting: Boolean): WorkspaceRestoreResult
}

class LocalWorkspaceRepository(
    private val store: LocalWorkspaceDatabase,
    private val backupDirectory: File? = null
) : WorkspaceRepository {
    override suspend fun tasks() = withContext(Dispatchers.IO) { store.listTasks() }
    override suspend fun addTask(title: String) {
        withContext(Dispatchers.IO) { store.addTask(title) }
    }
    override suspend fun setTaskCompleted(id: Long, completed: Boolean) {
        withContext(Dispatchers.IO) {
            check(store.setCompleted(id, completed)) { "This task is no longer available." }
        }
    }
    override suspend fun deleteTask(id: Long) {
        withContext(Dispatchers.IO) {
            check(store.deleteTask(id)) { "This task is no longer available." }
        }
    }

    override suspend fun missions() = withContext(Dispatchers.IO) { store.listMissions() }
    override suspend fun addMission(title: String) {
        withContext(Dispatchers.IO) { store.addMission(title) }
    }
    override suspend fun deleteMission(id: Long) {
        withContext(Dispatchers.IO) {
            check(store.deleteMission(id)) { "This mission is no longer available." }
        }
    }

    override suspend fun notes() = withContext(Dispatchers.IO) { store.listNotes() }
    override suspend fun addNote(title: String, body: String) {
        withContext(Dispatchers.IO) { store.addNote(title, body) }
    }
    override suspend fun deleteNote(id: Long) {
        withContext(Dispatchers.IO) {
            check(store.deleteNote(id)) { "This note is no longer available." }
        }
    }

    override suspend fun exportSnapshot(): String = withContext(Dispatchers.IO) {
        exportSnapshotBlocking()
    }

    override fun previewSnapshot(snapshot: String): WorkspaceBackupPreview =
        WorkspaceBackupCodec.preview(snapshot)

    override suspend fun restoreSnapshot(
        snapshot: String,
        replaceExisting: Boolean
    ): WorkspaceRestoreResult = withContext(Dispatchers.IO) {
        // Validate the entire document before writing a safety copy or touching SQLite.
        val parsed = WorkspaceBackupCodec.parse(snapshot)
        val directory = backupDirectory
            ?: error("Internal safety-backup storage is not configured.")
        check(directory.exists() || directory.mkdirs()) {
            "Could not create the internal safety-backup directory."
        }

        val safetySnapshot = exportSnapshotBlocking()
        val timestamp = System.currentTimeMillis()
        val finalBackup = File(directory, "before-restore-$timestamp-${UUID.randomUUID()}.json")
        val temporaryBackup = File.createTempFile("before-restore-", ".tmp", directory)
        try {
            temporaryBackup.writeText(safetySnapshot, Charsets.UTF_8)
            check(temporaryBackup.renameTo(finalBackup)) {
                "Could not save the safety backup. No workspace data was changed."
            }
        } finally {
            if (temporaryBackup.exists()) temporaryBackup.delete()
        }

        // The database applies all rows in one transaction; failures roll back.
        val counts = store.restoreWorkspace(parsed, replaceExisting)
        WorkspaceRestoreResult(
            addedTasks = counts.addedTasks,
            addedMissions = counts.addedMissions,
            addedNotes = counts.addedNotes,
            skippedTasks = counts.skippedTasks,
            skippedMissions = counts.skippedMissions,
            skippedNotes = counts.skippedNotes,
            safetyBackupFileName = finalBackup.name,
            replacedExistingData = replaceExisting
        )
    }

    private fun exportSnapshotBlocking(): String {
        val root = JSONObject()
            .put("format", "cgpt-lite-local-workspace")
            .put("schema_version", 1)
            .put("exported_at_epoch_ms", System.currentTimeMillis())

        root.put("tasks", JSONArray().apply {
            store.listTasks().forEach { task ->
                put(JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("created_at", task.createdAt)
                    .put("completed", task.isCompleted))
            }
        })
        root.put("research_missions", JSONArray().apply {
            store.listMissions().forEach { mission ->
                put(JSONObject()
                    .put("id", mission.id)
                    .put("title", mission.title)
                    .put("created_at", mission.createdAt)
                    .put("status", mission.status))
            }
        })
        root.put("knowledge_notes", JSONArray().apply {
            store.listNotes().forEach { note ->
                put(JSONObject()
                    .put("id", note.id)
                    .put("title", note.title)
                    .put("body", note.body)
                    .put("updated_at", note.updatedAt))
            }
        })
        return root.toString(2)
    }
}
