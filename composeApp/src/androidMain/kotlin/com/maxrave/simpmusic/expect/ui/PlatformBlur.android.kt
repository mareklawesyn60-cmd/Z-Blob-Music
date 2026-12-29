package com.maxrave.simpmusic.expect.ui

import android.os.Build

// Modifier.blur is backed by RenderEffect, added in API 31 (Android 12, VERSION_CODES.S). Below
// that the modifier is a documented no-op, so the style has to be gated rather than degraded.
actual fun isLyricsBlurSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@androidx.compose.runtime.Composable
actual fun SheetBackgroundBlur(enabled: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val view = androidx.compose.ui.platform.LocalView.current
    val radius = androidx.compose.animation.core.animateIntAsState(
        targetValue = if (enabled) 72 else 0,
        animationSpec = androidx.compose.animation.core.tween(320),
        label = "sheetBackgroundBlur",
    ).value
    androidx.compose.runtime.SideEffect {
        val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return@SideEffect
        if (radius > 0) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply { blurBehindRadius = radius }
        } else {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply { blurBehindRadius = 0 }
        }
    }
    androidx.compose.runtime.DisposableEffect(view) {
        onDispose {
            val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        }
    }
}
