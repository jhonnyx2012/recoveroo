package com.jhonnyb.recoveroo.data.preferences

import android.content.Context
import com.jhonnyb.recoveroo.domain.model.AppLanguage
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository
import java.util.Locale

fun createAndroidUserPreferencesRepository(
    context: Context,
): UserPreferencesRepository {
    val applicationContext = context.applicationContext
    val initialDeviceLanguage = AppLanguage.fromLanguageTag(Locale.getDefault().toLanguageTag())
    val dataStore = createAppPreferencesDataStore(
        producePath = {
            applicationContext.filesDir.resolve(APP_PREFERENCES_FILE_NAME).absolutePath
        },
    )
    return DataStoreUserPreferencesRepository(
        dataStore = dataStore,
        defaultAppLanguageProvider = { initialDeviceLanguage },
    )
}
