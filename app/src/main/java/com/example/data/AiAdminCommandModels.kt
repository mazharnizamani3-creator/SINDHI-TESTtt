package com.example.data

import android.net.Uri
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AiAttachmentKind(val label: String) {
    DOCUMENT("Document"),
    IMAGE("Image"),
    AUDIO("Audio"),
    VIDEO("Video")
}

data class AiAttachment(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val kind: AiAttachmentKind
)

enum class AiActionType(val wireValue: String, val label: String) {
    ADD_MCQS("add_mcqs", "Add MCQs"),
    UPDATE_IMAGE("update_image", "Update Image"),
    UPDATE_AUDIO("update_audio", "Update Audio"),
    UPLOAD_VIDEO("upload_video", "Upload Video"),
    UPDATE_ANNOUNCEMENT("update_announcement", "Update Announcement"),
    UPDATE_CONTENT("update_content", "Update Content");

    companion object {
        fun fromWire(raw: String): AiActionType =
            entries.firstOrNull { it.wireValue.equals(raw.trim(), ignoreCase = true) }
                ?: UPDATE_CONTENT
    }
}

data class AiAnnouncementDraft(
    val titleEn: String = "",
    val titleSd: String = "",
    val testDateTimeLabel: String = "",
    val customMessage: String = "",
    val announcePopupEnabled: Boolean = true,
    val enabled: Boolean = true
)

data class AiParsedCommand(
    val actionType: AiActionType,
    val summary: String,
    val targetSlot: String = "",
    val contentType: String = "",
    val mcqs: List<McqDoc> = emptyList(),
    val duplicateMcqsSkipped: Int = 0,
    val announcement: AiAnnouncementDraft? = null,
    val remarksConfig: DynamicRemarksConfigDoc? = null,
    val certificateConfig: CertificateConfigDoc? = null,
    val opportunity: OpportunityDoc? = null,
    val notice: NoticeDoc? = null,
    val videoDraft: VideoItem? = null,
    val mediaLabel: String = "",
    val rawJson: String = ""
)

@Keep
@IgnoreExtraProperties
data class AiActionLogDoc(
    @DocumentId val id: String = "",
    val prompt: String = "",
    val actionType: String = "",
    val summary: String = "",
    val attachmentNames: List<String> = emptyList(),
    val status: String = "applied",
    val adminEmail: String = "",
    val mediaUrl: String = "",
    val itemsAffected: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaOverrideDoc(
    @DocumentId val slot: String = "",
    val url: String = "",
    val kind: String = "image",
    val label: String = "",
    val mimeType: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DynamicRemarksConfigDoc(
    @DocumentId val id: String = "remarks_config",
    val below40: String = "",
    val range40to49: String = "",
    val range50to59: String = "",
    val range60to69: String = "",
    val range70to79: String = "",
    val range80to89: String = "",
    val range90plus: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)
