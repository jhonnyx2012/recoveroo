package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable

@Composable
expect fun AppForegroundEffect(onForeground: () -> Unit)
