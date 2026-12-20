package com.drdisagree.inventor.tech.cloud.drive.core.transfer

import com.drdisagree.inventor.tech.cloud.drive.core.media.LocalStreamServer
import com.drdisagree.inventor.tech.cloud.drive.core.media.MediaSourceFactory
import com.drdisagree.inventor.tech.cloud.drive.core.media.StreamedFrameSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val transferEngineModule = module {
    singleOf(::PreviewUploader)
    singleOf(::PartUploader)
    singleOf(::PartDownloader)
    single { UploadVerifier(get(), get(), get()) }
    singleOf(::DamagedUploads)
    singleOf(::LocalStreamServer)
    singleOf(::MediaSourceFactory)
    singleOf(::StreamedFrameSource)
    singleOf(::MissingSourceCleaner)
    singleOf(::TransferExecutor)
    singleOf(::TransferQueueDrainer)
}
