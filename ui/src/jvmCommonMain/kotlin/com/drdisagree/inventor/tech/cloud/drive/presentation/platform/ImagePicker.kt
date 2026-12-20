package com.drdisagree.inventor.tech.cloud.drive.presentation.platform

import androidx.compose.runtime.staticCompositionLocalOf

fun interface ImagePicker {

    fun pick(onPicked: (PickResult) -> Unit)
}

val LocalImagePicker = staticCompositionLocalOf<ImagePicker> {
    error("ImagePicker is not provided")
}
