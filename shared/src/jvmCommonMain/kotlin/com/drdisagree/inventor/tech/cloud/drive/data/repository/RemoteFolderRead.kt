package com.drdisagree.inventor.tech.cloud.drive.data.repository

import com.drdisagree.inventor.tech.cloud.drive.data.remote.telegram.RemoteFolderState

internal sealed interface RemoteFolderRead {
    data class Ok(val state: RemoteFolderState) : RemoteFolderRead
    data object Unreadable : RemoteFolderRead
    data object Unavailable : RemoteFolderRead
}
