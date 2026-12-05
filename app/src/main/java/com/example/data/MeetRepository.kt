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

    suspend fun ensureSeeded() {
        if (dao.getMeetCount() == 0) {
            val sample = SampleMeetData.createSampleWorkspace()
            saveWorkspace(sample)
        }
    }

    suspend fun saveWorkspace(workspace: MeetWorkspace) {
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

    suspend fun resetSampleData(): MeetWorkspace {
        val sample = SampleMeetData.createSampleWorkspace()
        saveWorkspace(sample)
        return sample
    }
}
