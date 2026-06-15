package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT COUNT(*) FROM users")
    fun getUsersCountFlow(): Flow<Int>
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE id = 1 LIMIT 1")
    suspend fun getActiveSession(): SessionEntity?

    @Query("SELECT * FROM sessions WHERE id = 1 LIMIT 1")
    fun getActiveSessionFlow(): Flow<SessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createSession(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = 1")
    suspend fun deleteSession()
}

@Dao
interface DesignProjectDao {
    @Query("SELECT * FROM design_projects WHERE userEmail = :email ORDER BY createdAt DESC")
    fun getProjectsForUser(email: String): Flow<List<DesignProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: DesignProjectEntity)

    @Delete
    suspend fun deleteProject(project: DesignProjectEntity)

    @Query("DELETE FROM design_projects WHERE userEmail = :email")
    suspend fun clearProjectsForUser(email: String)

    @Query("SELECT COUNT(*) FROM design_projects WHERE userEmail = :email")
    fun getProjectCountForUserFlow(email: String): Flow<Int>
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY createdAt DESC")
    fun getAllTemplatesFlow(): Flow<List<TemplateEntity>>

    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    suspend fun getTemplateById(id: Int): TemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<TemplateEntity>)

    @Query("SELECT COUNT(*) FROM templates")
    fun getTemplatesCountFlow(): Flow<Int>
}
