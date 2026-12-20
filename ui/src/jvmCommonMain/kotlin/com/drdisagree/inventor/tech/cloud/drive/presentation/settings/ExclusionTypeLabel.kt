package com.drdisagree.inventor.tech.cloud.drive.presentation.settings

import androidx.compose.runtime.Composable
import com.drdisagree.inventor.tech.cloud.drive.domain.model.ExclusionType
import com.drdisagree.inventor.tech.cloud.drive.resources.Res
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_extension
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_file
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_folder
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_hidden
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_max_size
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_mime
import com.drdisagree.inventor.tech.cloud.drive.resources.exclusions_type_pattern
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun labelFor(type: ExclusionType): String = when (type) {
    ExclusionType.FILE_PATH -> stringResource(Res.string.exclusions_type_file)
    ExclusionType.FOLDER_PATH -> stringResource(Res.string.exclusions_type_folder)
    ExclusionType.EXTENSION -> stringResource(Res.string.exclusions_type_extension)
    ExclusionType.MIME_TYPE -> stringResource(Res.string.exclusions_type_mime)
    ExclusionType.PATH_PATTERN -> stringResource(Res.string.exclusions_type_pattern)
    ExclusionType.MAX_SIZE -> stringResource(Res.string.exclusions_type_max_size)
    ExclusionType.HIDDEN -> stringResource(Res.string.exclusions_type_hidden)
}
