package com.drdisagree.inventor.tech.cloud.drive.presentation.note

sealed interface MarkdownAction {
    data class Wrap(val prefix: String, val suffix: String = prefix) : MarkdownAction
    data class LinePrefix(val prefix: String) : MarkdownAction
    data object Link : MarkdownAction
}
