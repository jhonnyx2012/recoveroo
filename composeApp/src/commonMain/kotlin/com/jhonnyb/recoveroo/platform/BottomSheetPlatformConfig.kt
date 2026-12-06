package com.jhonnyb.recoveroo.platform

/**
 * Whether [com.jhonnyb.recoveroo.ui.components.RecoverooModalBottomSheet] should use the
 * release-gated drag-to-dismiss workaround instead of Material 3's built-in sheet drag gestures.
 *
 * Android keeps stock Material 3 sheet drag behavior (`false`), while iOS enables the
 * release-gated handler (`true`) to prevent eager mid-drag dismissal.
 */
expect val useReleaseGatedBottomSheetDrag: Boolean
