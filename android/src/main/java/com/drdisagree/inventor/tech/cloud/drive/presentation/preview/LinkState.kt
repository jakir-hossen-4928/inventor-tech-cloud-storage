package com.drdisagree.inventor.tech.cloud.drive.presentation.preview

import com.drdisagree.inventor.tech.cloud.drive.domain.model.LinkMetadata

internal sealed interface LinkState {
    data object Loading : LinkState
    data object Bare : LinkState
    data class Article(val metadata: LinkMetadata) : LinkState
}
