package com.cgptlite.app.data

import org.json.JSONArray
import org.json.JSONObject

data class WorkspaceBackupPreview(
    val taskCount: Int,
    val missionCount: Int,
    val noteCount: Int
)

data class WorkspaceRestoreCounts(
    val addedTasks: Int,
    val addedMissions: Int,
    val addedNotes: Int,
    val skippedTasks: Int,
    val skippedMissions: Int,
    val skippedNotes: Int
)

data class WorkspaceRestoreResult(
    val addedTasks: Int,
    val addedMissions: Int,
    val addedNotes: Int,
    val skippedTasks: Int,
    val skippedMissions: Int,
    val skippedNotes: Int,
    val safetyBackupFileName: String,
    val replacedExistingData: Boolean
) {
    val preview: WorkspaceBackupPreview
        get() = WorkspaceBackupPreview(
            taskCount = addedTasks + skippedTasks,
            missionCount = addedMissions + skippedMissions,
            noteCount = addedNotes + skippedNotes
        )
}

internal data class BackupTask(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val completed: Boolean
)

internal data class BackupMission(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val status: String
)

internal data class BackupNote(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAt: Long
)

internal data class ParsedWorkspaceBackup(
    val tasks: List<BackupTask>,
    val missions: List<BackupMission>,
    val notes: List<BackupNote>
) {
    val preview = WorkspaceBackupPreview(tasks.size, missions.size, notes.size)
}

/**
 * Strict parser for the version-1 local workspace export format.
 * Validation is completed before any database transaction begins.
 */
object WorkspaceBackupCodec {
    const val MAX_BACKUP_BYTES = 5 * 1024 * 1024
    private const val MAX_RECORDS_PER_COLLECTION = 10_000
    private const val FORMAT = "cgpt-lite-local-workspace"
    private const val SCHEMA_VERSION = 1

    fun preview(json: String): WorkspaceBackupPreview = parse(json).preview

    internal fun parse(json: String): ParsedWorkspaceBackup {
        require(json.toByteArray(Charsets.UTF_8).size <= MAX_BACKUP_BYTES) {
            "Backup is larger than the 5 MB limit."
        }
        val root = try {
            JSONObject(json)
        } catch (error: Exception) {
            throw IllegalArgumentException("Backup is not valid JSON.", error)
        }

        require(root.requiredString("format") == FORMAT) {
            "This file is not a C~GPT-LITE workspace backup."
        }
        require(root.requiredLong("schema_version") == SCHEMA_VERSION.toLong()) {
            "This backup version is not supported."
        }
        root.requiredLong("exported_at_epoch_ms").also {
            require(it >= 0) { "Backup timestamp is invalid." }
        }

        val tasks = root.requiredArray("tasks").parseItems("tasks") { item ->
            BackupTask(
                id = item.requiredPositiveId(),
                title = item.requiredTitle(),
                createdAt = item.requiredNonNegativeLong("created_at"),
                completed = item.requiredBoolean("completed")
            )
        }
        val missions = root.requiredArray("research_missions").parseItems("research_missions") { item ->
            val status = item.requiredString("status")
            require(status == "PLANNED") { "Unsupported research mission status: $status." }
            BackupMission(
                id = item.requiredPositiveId(),
                title = item.requiredTitle(),
                createdAt = item.requiredNonNegativeLong("created_at"),
                status = status
            )
        }
        val notes = root.requiredArray("knowledge_notes").parseItems("knowledge_notes") { item ->
            val body = item.requiredString("body")
            require(body.isNotBlank() && body.length <= 20_000 && body == body.trim()) {
                "A note body must contain 1–20,000 trimmed characters."
            }
            BackupNote(
                id = item.requiredPositiveId(),
                title = item.requiredTitle(),
                body = body,
                updatedAt = item.requiredNonNegativeLong("updated_at")
            )
        }

        require(tasks.map { it.id }.toSet().size == tasks.size) { "Backup contains duplicate task IDs." }
        require(missions.map { it.id }.toSet().size == missions.size) { "Backup contains duplicate mission IDs." }
        require(notes.map { it.id }.toSet().size == notes.size) { "Backup contains duplicate note IDs." }

        return ParsedWorkspaceBackup(tasks, missions, notes)
    }

    private inline fun <T> JSONArray.parseItems(
        collectionName: String,
        parser: (JSONObject) -> T
    ): List<T> {
        require(length() <= MAX_RECORDS_PER_COLLECTION) {
            "Backup contains too many records in $collectionName."
        }
        return (0 until length()).map { index ->
            val value = opt(index)
            require(value is JSONObject) { "Backup $collectionName[$index] must be an object." }
            parser(value)
        }
    }

    private fun JSONObject.requiredArray(key: String): JSONArray {
        val value = opt(key)
        require(value is JSONArray) { "Backup is missing the '$key' collection." }
        return value
    }

    private fun JSONObject.requiredString(key: String): String {
        val value = opt(key)
        require(value is String) { "Backup field '$key' must be text." }
        return value
    }

    private fun JSONObject.requiredLong(key: String): Long {
        val value = opt(key)
        require(value is Number) { "Backup field '$key' must be a number." }
        val number = value.toDouble()
        val longValue = value.toLong()
        require(number.isFinite() && number == longValue.toDouble()) {
            "Backup field '$key' must be a whole number."
        }
        return longValue
    }

    private fun JSONObject.requiredNonNegativeLong(key: String): Long =
        requiredLong(key).also { require(it >= 0) { "Backup field '$key' cannot be negative." } }

    private fun JSONObject.requiredPositiveId(): Long =
        requiredLong("id").also { require(it > 0) { "Backup record IDs must be positive." } }

    private fun JSONObject.requiredTitle(): String =
        requiredString("title").also {
            require(it.isNotBlank() && it.length <= 200 && it == it.trim()) {
                "Backup titles must contain 1–200 trimmed characters."
            }
        }

    private fun JSONObject.requiredBoolean(key: String): Boolean {
        val value = opt(key)
        require(value is Boolean) { "Backup field '$key' must be true or false." }
        return value
    }
}
