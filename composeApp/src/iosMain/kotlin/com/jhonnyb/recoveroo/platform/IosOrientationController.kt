package com.jhonnyb.recoveroo.platform

import platform.UIKit.UIApplication
import platform.UIKit.UIDevice
import platform.UIKit.UIInterfaceOrientationMask
import platform.UIKit.UIInterfaceOrientationMaskAll
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.UIWindowSceneGeometryPreferencesIOS
import platform.UIKit.setNeedsUpdateOfSupportedInterfaceOrientations

object IosOrientationController {
    var supportedInterfaceOrientations: UIInterfaceOrientationMask =
        UIInterfaceOrientationMaskAll
        private set

    fun requestLandscape() {
        supportedInterfaceOrientations = UIInterfaceOrientationMaskLandscape
        applyOrientationPreference(UIInterfaceOrientationMaskLandscape)
    }

    fun restoreNaturalOrientation() {
        supportedInterfaceOrientations = UIInterfaceOrientationMaskAll
        applyOrientationPreference(UIInterfaceOrientationMaskAll)
    }

    private fun applyOrientationPreference(mask: UIInterfaceOrientationMask) {
        val scenes = UIApplication.sharedApplication.connectedScenes
        for (scene in scenes) {
            val windowScene = scene as? UIWindowScene ?: continue
            for (windowObject in windowScene.windows) {
                val window = windowObject as? UIWindow ?: continue
                window.rootViewController?.setNeedsUpdateOfSupportedInterfaceOrientations()
            }
            val majorOsVersion = UIDevice.currentDevice.systemVersion
                .substringBefore('.')
                .toIntOrNull() ?: 16
            if (majorOsVersion >= 16) {
                val preferences = UIWindowSceneGeometryPreferencesIOS(interfaceOrientations = mask)
                windowScene.requestGeometryUpdateWithPreferences(
                    geometryPreferences = preferences,
                    errorHandler = null,
                )
            }
        }
    }
}
