package com.jhonnyb.recoveroo.dependencyinjection

import com.jhonnyb.recoveroo.data.preferences.createIosUserPreferencesRepository
import com.jhonnyb.recoveroo.data.repository.AppDatabaseRepositories
import com.jhonnyb.recoveroo.data.repository.createIosAppDatabaseRepositories
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator
import com.jhonnyb.recoveroo.platform.AppleAudioCueService
import com.jhonnyb.recoveroo.platform.AppleMediaAssetLocator
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single<AudioCueService> { AppleAudioCueService() }
    single<MediaAssetLocator> { AppleMediaAssetLocator() }
    single<UserPreferencesRepository> {
        createIosUserPreferencesRepository()
    }
    single<AppDatabaseRepositories> {
        createIosAppDatabaseRepositories(jsonSource = get())
    }
    single<ExerciseCatalogRepository> { get<AppDatabaseRepositories>().exerciseCatalogRepository }
    single<RoutineRepository> { get<AppDatabaseRepositories>().routineRepository }
    single<SessionLogRepository> { get<AppDatabaseRepositories>().sessionLogRepository }
}
