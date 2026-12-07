package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplicationWillEnterForegroundNotification

@Composable
actual fun AppForegroundEffect(onForeground: () -> Unit) {
    val latestOnForeground by rememberUpdatedState(onForeground)

    DisposableEffect(Unit) {
        val center = NSNotificationCenter.defaultCenter
        val observer = center.addObserverForName(
            name = UIApplicationWillEnterForegroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ ->
            latestOnForeground()
        }
        onDispose {
            center.removeObserver(observer)
        }
    }
}
