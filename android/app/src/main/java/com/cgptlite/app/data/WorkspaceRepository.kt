package com.cgptlite.app.data

import com.cgptlite.app.home.HomeTask
import com.cgptlite.app.data.local.LocalWorkspaceDatabase
import com.cgptlite.app.home.KnowledgeNote
import com.cgptlite.app.home.ResearchMission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
}
