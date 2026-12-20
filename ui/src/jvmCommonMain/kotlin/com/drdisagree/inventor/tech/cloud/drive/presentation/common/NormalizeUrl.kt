package com.drdisagree.inventor.tech.cloud.drive.presentation.common

import com.drdisagree.inventor.tech.cloud.drive.core.files.Urls

fun normalizeUrl(url: String): String = Urls.normalize(url)
