package com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.inventor.tech.cloud.drive.presentation.navigation.LocalBottomBarHeight

/** Read per screen, so an outgoing screen's padding stays steady while it animates away. */
@Composable
internal fun UnderBottomBar(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalBottomBarInset provides LocalBottomBarHeight.current,
        content = content
    )
}
