package com.jhonnyb.recoveroo.dependencyinjection

import androidx.lifecycle.viewModelScope
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator
import com.jhonnyb.recoveroo.domain.service.SessionAudioCueScriptResolver
import com.jhonnyb.recoveroo.fakes.FakeAudioCueService
import com.jhonnyb.recoveroo.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.recoveroo.fakes.FakeMediaAssetLocator
import com.jhonnyb.recoveroo.fakes.FakeRoutineRepository
import com.jhonnyb.recoveroo.fakes.FakeSessionLogRepository
import com.jhonnyb.recoveroo.fakes.FakeUserPreferencesRepository
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInViewModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.recoveroo.presentation.progress.ProgressViewModel
import com.jhonnyb.recoveroo.presentation.routines.RoutinesViewModel
import com.jhonnyb.recoveroo.presentation.settings.SettingsViewModel
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.recoveroo.presentation.today.TodayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class DependencyInjectionGraphTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun applicationModuleResolvesDomainContractsAndPresentationViewModels() {
        val testDataModule = module {
            single<AudioCueService> { FakeAudioCueService() }
            single<MediaAssetLocator> { FakeMediaAssetLocator() }
            single<UserPreferencesRepository> { FakeUserPreferencesRepository() }
            single<ExerciseCatalogRepository> { FakeExerciseCatalogRepository() }
            single<RoutineRepository> { FakeRoutineRepository() }
            single<SessionLogRepository> { FakeSessionLogRepository() }
        }
        val koin = startKoin {
            modules(testDataModule, applicationModule)
        }.koin

        assertNotNull(koin.get<ExerciseCatalogJsonSource>())
        assertNotNull(koin.get<UserPreferencesRepository>())
        assertNotNull(koin.get<ExerciseCatalogRepository>())
        assertNotNull(koin.get<RoutineRepository>())
        assertNotNull(koin.get<SessionLogRepository>())
        assertNotNull(koin.get<AudioCueService>())
        assertNotNull(koin.get<SessionAudioCueScriptResolver>())
        assertNotNull(koin.get<MediaAssetLocator>())
        assertNotNull(koin.get<ApplicationShellViewModel>()).viewModelScope.cancel()
        assertNotNull(koin.get<TodayViewModel>()).viewModelScope.cancel()
        assertNotNull(koin.get<RoutinesViewModel>()).viewModelScope.cancel()
        assertNotNull(koin.get<ProgressViewModel>()).viewModelScope.cancel()
        assertNotNull(koin.get<SettingsViewModel>()).viewModelScope.cancel()
        assertNotNull(
            koin.get<RoutineEditorViewModel> {
                parametersOf(null)
            },
        ).viewModelScope.cancel()
        assertNotNull(
            koin.get<ExerciseLibraryPickerViewModel> {
                parametersOf(listOf("ex-cat-cow"))
            },
        ).viewModelScope.cancel()
        assertNotNull(
            koin.get<GuidedSessionPlayerViewModel> {
                parametersOf("routine-1")
            },
        ).viewModelScope.cancel()
        assertNotNull(
            koin.get<PostSessionCheckInViewModel> {
                parametersOf("completed-session")
            },
        ).viewModelScope.cancel()
    }
}
