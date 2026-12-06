package com.jhonnyb.recoveroo.dependencyinjection

import com.jhonnyb.recoveroo.data.preferences.createAndroidUserPreferencesRepository
import com.jhonnyb.recoveroo.data.repository.AppDatabaseRepositories
import com.jhonnyb.recoveroo.data.repository.createAndroidAppDatabaseRepositories
import com.jhonnyb.recoveroo.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.recoveroo.domain.repository.RoutineRepository
import com.jhonnyb.recoveroo.domain.repository.SessionLogRepository
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.MediaAssetLocator
import com.jhonnyb.recoveroo.platform.AndroidAudioCueService
import com.jhonnyb.recoveroo.platform.AndroidMediaAssetLocator
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single<AudioCueService> {
        AndroidAudioCueService(context = androidContext())
    }
    single<MediaAssetLocator> {
        AndroidMediaAssetLocator(context = androidContext())
    }
    single<UserPreferencesRepository> {
        createAndroidUserPreferencesRepository(context = androidContext())
    }
    single<AppDatabaseRepositories> {
        createAndroidAppDatabaseRepositories(
            context = androidContext(),
            jsonSource = get(),
        )
    }
    single<ExerciseCatalogRepository> { get<AppDatabaseRepositories>().exerciseCatalogRepository }
    single<RoutineRepository> { get<AppDatabaseRepositories>().routineRepository }
    single<SessionLogRepository> { get<AppDatabaseRepositories>().sessionLogRepository }
}
