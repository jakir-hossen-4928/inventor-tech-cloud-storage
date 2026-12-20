package com.drdisagree.inventor.tech.cloud.drive.presentation.collection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.drdisagree.inventor.tech.cloud.drive.presentation.gallery.GalleryScreen
import com.drdisagree.inventor.tech.cloud.drive.presentation.preview.PreviewSequence
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.album_not_in_folder
import com.drdisagree.inventor.tech.cloud.drive.resources.collection_archived_title
import com.drdisagree.inventor.tech.cloud.drive.resources.collection_hidden_title
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CollectionSections(
    archived: Boolean,
    onBack: () -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    files: @Composable (onShowGallery: () -> Unit) -> Unit
) {
    var gallery by rememberSaveable { mutableStateOf(false) }
    val sections = rememberSaveableStateHolder()
    sections.SaveableStateProvider(if (gallery) "gallery" else "files") {
        if (gallery) {
            CollectionGallery(archived, onBack, onOpenFile, onShowFiles = { gallery = false })
        } else {
            files { gallery = true }
        }
    }
}

@Serializable
internal data class CollectionGalleryRoute(
    val archived: Boolean,
    val folderId: String?,
    val title: String,
    val overview: Boolean
)

/** Keep album navigation inside the collection, with its own GalleryViewModel per entry. */
@Composable
private fun CollectionGallery(
    archived: Boolean,
    onBack: () -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onShowFiles: () -> Unit
) {
    val albums = rememberNavController()
    val title = stringResource(
        if (archived) Res.string.collection_archived_title else Res.string.collection_hidden_title
    )
    val unfiled = stringResource(Res.string.album_not_in_folder)
    NavHost(albums, startDestination = CollectionGalleryRoute(archived, null, title, overview = true)) {
        composable<CollectionGalleryRoute> { entry ->
            GalleryScreen(
                onOpenFile = onOpenFile,
                onOpenAlbum = { album ->
                    albums.navigate(
                        CollectionGalleryRoute(archived, album.folderId, album.name ?: unfiled, overview = false)
                    )
                },
                onOpenFolder = null,
                onBack = {
                    if (albums.previousBackStackEntry == null) onBack() else albums.popBackStack()
                },
                onShowFiles = onShowFiles.takeIf { entry.toRoute<CollectionGalleryRoute>().overview }
            )
        }
    }
}
