package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import com.jhonnyb.recoveroo.domain.model.AppLanguage

@Composable
expect fun ProvideAppLocale(
    appLanguage: AppLanguage,
    content: @Composable () -> Unit,
)
