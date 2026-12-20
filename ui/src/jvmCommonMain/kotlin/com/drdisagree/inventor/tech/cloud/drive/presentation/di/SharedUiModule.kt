package com.drdisagree.inventor.tech.cloud.drive.presentation.di

import com.drdisagree.inventor.tech.cloud.drive.presentation.AppViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.channels.ChannelsViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.collection.CollectionViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.FileClipboard
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.FilesViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.gallery.GalleryViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.home.HomeViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.onboarding.OnboardingViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.note.NoteEditorViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.preview.PreviewContentResolver
import com.drdisagree.inventor.tech.cloud.drive.presentation.preview.PreviewViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.proxy.ProxyViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.search.SearchViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.ExclusionsViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.settings.SettingsViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.transfers.TransfersViewModel
import com.drdisagree.inventor.tech.cloud.drive.presentation.trash.TrashViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.drdisagree.inventor.tech.cloud.drive.presentation.common.UserNotices

val sharedUiModule = module {
    singleOf(::PreviewContentResolver)
    singleOf(::FileClipboard)
    single { UserNotices() }
    viewModelOf(::AppViewModel)
    viewModelOf(::PreviewViewModel)
    viewModelOf(::ChannelsViewModel)
    viewModelOf(::CollectionViewModel)
    viewModelOf(::FilesViewModel)
    viewModelOf(::GalleryViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::NoteEditorViewModel)
    viewModelOf(::ProxyViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ExclusionsViewModel)
    viewModelOf(::TransfersViewModel)
    viewModelOf(::TrashViewModel)
}
