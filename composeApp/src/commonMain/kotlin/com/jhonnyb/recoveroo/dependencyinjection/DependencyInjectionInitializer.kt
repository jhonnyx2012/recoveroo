package com.jhonnyb.recoveroo.dependencyinjection

import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.recoveroo.domain.service.SessionAudioCueScriptResolver
import com.jhonnyb.recoveroo.platform.ComposeResourceAudioCueScriptResolver
import com.jhonnyb.recoveroo.platform.ComposeResourceExerciseCatalogJsonSource
import com.jhonnyb.recoveroo.presentation.checkin.PostSessionCheckInViewModel
import com.jhonnyb.recoveroo.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.recoveroo.presentation.editor.decodePickedExerciseConfigurations
import com.jhonnyb.recoveroo.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.recoveroo.presentation.progress.ProgressViewModel
import com.jhonnyb.recoveroo.presentation.routines.RoutinesViewModel
import com.jhonnyb.recoveroo.presentation.settings.SettingsViewModel
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.recoveroo.presentation.today.TodayViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val applicationModule = module {
    single<ExerciseCatalogJsonSource> { ComposeResourceExerciseCatalogJsonSource() }
    single<SessionAudioCueScriptResolver> { ComposeResourceAudioCueScriptResolver() }
    viewModel {
        ApplicationShellViewModel(
            userPreferencesRepository = get(),
            exerciseCatalogRepository = get(),
            audioCueService = get(),
        )
    }
    viewModel { TodayViewModel(routineRepository = get(), sessionLogRepository = get()) }
    viewModel { RoutinesViewModel(routineRepository = get()) }
    viewModel { ProgressViewModel(sessionLogRepository = get()) }
    viewModel { SettingsViewModel(userPreferencesRepository = get(), audioCueService = get()) }
    viewModel { parameters ->
        PostSessionCheckInViewModel(sessionLogId = parameters.get(), sessionLogRepository = get())
    }
    viewModel { parameters ->
        RoutineEditorViewModel(
            routineRepository = get(),
            exerciseCatalogRepository = get(),
            routineId = parameters.getOrNull<String>(),
            userPreferencesRepository = get(),
            audioCueService = get(),
        )
    }
    viewModel { parameters ->
        val initialConfigurations = decodePickedExerciseConfigurations(
            parameters.getOrNull<String>().orEmpty(),
        )
        ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = get(),
            initialSelectedExerciseIds = parameters.getOrNull<List<String>>().orEmpty(),
            initialConfigurations = initialConfigurations,
            userPreferencesRepository = get(),
            audioCueService = get(),
        )
    }
    viewModel { parameters ->
        GuidedSessionPlayerViewModel(
            routineRepository = get(),
            sessionLogRepository = get(),
            userPreferencesRepository = get(),
            audioCueService = get(),
            audioCueScriptResolver = get(),
            mediaAssetLocator = get(),
            routineIdentifier = parameters.getOrNull<String>(),
        )
    }
}

private var activeKoinApplication: KoinApplication? = null

fun initializeDependencyInjection(
    applicationConfiguration: KoinAppDeclaration = {},
): KoinApplication {
    activeKoinApplication?.let { return it }
    val createdApplication = startKoin {
        applicationConfiguration()
        modules(platformDataModule(), applicationModule)
    }
    activeKoinApplication = createdApplication
    return createdApplication
}
