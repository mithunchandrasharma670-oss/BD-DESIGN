package com.example.data.repository

import com.example.data.database.DesignProjectDao
import com.example.data.database.DesignProjectEntity
import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val projectDao: DesignProjectDao) {

    fun getProjectsForUser(email: String): Flow<List<DesignProjectEntity>> {
        return projectDao.getProjectsForUser(email)
    }

    fun getProjectCountForUser(email: String): Flow<Int> {
        return projectDao.getProjectCountForUserFlow(email)
    }

    suspend fun createProject(
        email: String,
        prompt: String,
        title: String,
        category: String,
        stylePreset: String,
        thumbnailColorHex: Long,
        generatedJson: String? = null
    ) {
        val project = DesignProjectEntity(
            userEmail = email,
            prompt = prompt,
            title = title,
            category = category,
            stylePreset = stylePreset,
            thumbnailColorHex = thumbnailColorHex,
            generatedJson = generatedJson
        )
        projectDao.insertProject(project)
    }

    suspend fun deleteProject(project: DesignProjectEntity) {
        projectDao.deleteProject(project)
    }

    suspend fun clearAllProjectsForUser(email: String) {
        projectDao.clearProjectsForUser(email)
    }
}
