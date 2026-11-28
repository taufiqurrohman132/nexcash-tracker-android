package com.monic.app.feature.transaction.presentation.detail.model


data class AttachmentUiModel(
    val fileName: String,
    val fileSizeLabel: String,
    val thumbnailUri: String?,
)