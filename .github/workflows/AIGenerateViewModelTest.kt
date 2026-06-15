package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.database.SessionEntity
import com.example.data.database.UserEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.ProjectRepository
import com.example.ui.aigenerate.AIGenerateViewModel
import com.example.ui.aigenerate.AIGeneratorState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AIGenerateViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var db: AppDatabase
    private lateinit var authRepository: AuthRepository
    private lateinit var projectRepository: ProjectRepository
    private lateinit var viewModel: AIGenerateViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // In-memory Room database setup
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
            
        authRepository = AuthRepository(db.userDao(), db.sessionDao())
        projectRepository = ProjectRepository(db.designProjectDao())
        
        viewModel = AIGenerateViewModel(authRepository, projectRepository)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialStateIsIdle() = runTest {
        assertEquals(AIGeneratorState.Idle, viewModel.generatorState.value)
        assertEquals("", viewModel.promptInput.value)
        assertEquals("", viewModel.editorTitle.value)
    }

    @Test
    fun testUpdatePromptInput() = runTest {
        viewModel.updatePromptInput("Create a majestic mountain landscape")
        assertEquals("Create a majestic mountain landscape", viewModel.promptInput.value)
    }

    @Test
    fun testLocalOfflineSandboxGenerationWithMockPreset() = runTest(testDispatcher) {
        viewModel.updatePromptInput("Create a mobile shop offer poster")
        viewModel.generateDesign("Create a mobile shop offer poster")
        
        // Advance virtual time for simulated delay inside ViewModel
        testScheduler.advanceTimeBy(1500)
        
        val state = viewModel.generatorState.value
        assertTrue(state is AIGeneratorState.Success)
        
        val successState = state as AIGeneratorState.Success
        assertEquals("Mobile Shop Offer", successState.design.title)
        assertEquals("#0D6EFD", successState.design.backgroundColor)
        assertEquals("Mega Mobile Sale", successState.design.headline)
        
        // Ensure synchronized editor fields match
        assertEquals("Mobile Shop Offer", viewModel.editorTitle.value)
        assertEquals("Mega Mobile Sale", viewModel.editorHeadline.value)
        assertEquals("#0D6EFD", viewModel.editorBgColor.value)
    }

    @Test
    fun testSaveSynthesizedDesignCreatesSQLiteProject() = runTest(testDispatcher) {
        // Setup authenticated session first
        val mockUser = UserEntity("test@example.com", "HashedPass", "Creative Designer", isGoogleUser = false, avatarUrl = "")
        db.userDao().insertUser(mockUser)
        db.sessionDao().createSession(SessionEntity(1, "test@example.com", System.currentTimeMillis()))
        
        // Directly verify session setup in DAO
        val session = db.sessionDao().getActiveSession()
        assertNotNull(session)
        assertEquals("test@example.com", session?.userEmail)

        // Populate editor fields
        viewModel.editorTitle.value = "Campaign Banner"
        viewModel.editorHeadline.value = "Unlock Creativity Now"
        viewModel.editorSubheadline.value = "Best in class tools."
        viewModel.editorBgColor.value = "#FFEC4899"
        
        var wasSaved = false
        viewModel.saveSynthesizedDesign(
            onComplete = { label ->
                assertEquals("Campaign Banner", label)
                wasSaved = true
            },
            onError = {
                fail("Should not encounter errors: $it")
            }
        )
        
        // Let insertion run on thread dispatcher
        testScheduler.advanceUntilIdle()
        assertTrue(wasSaved)
        
        // Verify projection collection in DB
        val projects = db.designProjectDao().getProjectsForUser("test@example.com").first()
        assertEquals(1, projects.size)
        assertEquals("Campaign Banner", projects[0].title)
        assertEquals("AI Generated", projects[0].category)
        assertNotNull(projects[0].generatedJson)
        // Check background color parsing saved properly (FFEC4899 in hex long)
        assertEquals(0xFFEC4899, projects[0].thumbnailColorHex)
    }
}
