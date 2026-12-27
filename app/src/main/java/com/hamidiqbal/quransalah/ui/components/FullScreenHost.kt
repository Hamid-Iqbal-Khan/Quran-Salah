package com.hamidiqbal.quransalah.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Full-screen pages (store editor, product page, cart, checkout, orders…) are drawn in a layer on top of the
 * app instead of in separate pop-up windows. Pop-up windows don't receive the screen's safe-area sizes on
 * some phones, which hid bottom buttons behind the gesture bar; inside the app the safe area is always known.
 */
private object FullScreenHost {
    val pages = mutableStateListOf<Pair<Any, @Composable () -> Unit>>()
}

/** Put once, as the last child of the app's root Box. */
@Composable
fun FullScreenHostLayer() {
    FullScreenHost.pages.forEach { (k, page) -> key(k) { page() } }
}

/**
 * Shows [content] as a full-screen page above everything (bottom bar included) while this is in composition.
 * [dimmed] = a dark backdrop with the content centred (for card-style forms) instead of a full page.
 */
@Composable
fun FullScreenPage(
    onDismiss: () -> Unit,
    dimmed: Boolean = false,
    dismissOnBack: Boolean = true,
    content: @Composable () -> Unit
) {
    val token = remember { Any() }
    val latestContent by rememberUpdatedState(content)
    val latestDismiss by rememberUpdatedState(onDismiss)
    val page: @Composable () -> Unit = remember {
        {
            BackHandler(enabled = true) { if (dismissOnBack) latestDismiss() }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(if (dimmed) Color(0x99000000) else MaterialTheme.colorScheme.background)
                    // Swallow every touch so nothing underneath reacts
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    },
                contentAlignment = Alignment.Center
            ) { latestContent() }
        }
    }
    DisposableEffect(token) {
        FullScreenHost.pages.add(token to page)
        onDispose { FullScreenHost.pages.removeAll { it.first === token } }
    }
}
