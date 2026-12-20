package com.drdisagree.inventor.tech.cloud.drive.presentation.onboarding.steps

import androidx.compose.runtime.Composable
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.app_name
import com.drdisagree.inventor.tech.cloud.drive.resources.desktop_app_name
import com.drdisagree.inventor.tech.cloud.drive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.inventor.tech.cloud.drive.resources.ic_launcher_monochrome
import com.drdisagree.inventor.tech.cloud.drive.resources.onboarding_files_live_own_private
import com.drdisagree.inventor.tech.cloud.drive.resources.onboarding_get_started
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.drdisagree.inventor.tech.cloud.drive.presentation.onboarding.components.OnboardingPage
import com.drdisagree.inventor.tech.cloud.drive.presentation.onboarding.components.BigButton

@Composable
internal fun WelcomeStep(onContinue: () -> Unit) {
    OnboardingPage(
        iconPainter = painterResource(Res.drawable.ic_launcher_monochrome),
        title = stringResource(
            if (LocalPlatformCapabilities.current.usesPointerSelection) Res.string.desktop_app_name
            else Res.string.app_name
        ),
        description = stringResource(Res.string.onboarding_files_live_own_private)
    ) {
        BigButton(label = stringResource(Res.string.onboarding_get_started), onClick = onContinue)
    }
}
