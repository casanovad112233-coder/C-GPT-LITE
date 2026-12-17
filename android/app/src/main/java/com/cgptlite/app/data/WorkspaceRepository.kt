package com.cgptlite.app.data

import com.cgptlite.app.home.HomeTask
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import com.cgptlite.app.home.KnowledgeNote
import com.cgptlite.app.home.ResearchMission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
}

class LocalWorkspaceRepository(
    private val store: LocalWorkspaceDatabase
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
        root.toString(2)
    }
}
