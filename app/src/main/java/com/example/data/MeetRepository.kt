package com.example.data

import com.example.engine.ReportGenerator
import com.example.model.MeetWorkspace
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MeetRepository(private val dao: MeetWorkspaceDao) {

    val allMeets: Flow<List<MeetWorkspace>> = dao.observeAllMeets().map { entities ->
        entities.mapNotNull { entity ->
            ReportGenerator.importWorkspaceJson(entity.workspaceJson).getOrNull()
        }
    }

    suspend fun saveWorkspace(workspace: MeetWorkspace) {
        if (workspace.meet.id.isBlank()) return
        val json = ReportGenerator.exportWorkspaceJson(workspace)
        val entity = MeetWorkspaceEntity(
            id = workspace.meet.id,
            name = workspace.meet.name,
            courseCode = workspace.meet.course.code,
            startDateIso = workspace.meet.startDateIso,
            updatedAtMillis = System.currentTimeMillis(),
            workspaceJson = json
        )
        dao.upsertMeet(entity)
    }

    suspend fun deleteMeet(meetId: String) {
        dao.deleteMeetById(meetId)
    }

    suspend fun clearAllMeets() {
        dao.deleteAllMeets()
    }
}
