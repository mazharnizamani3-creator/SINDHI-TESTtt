package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object FirebaseStorageUploadHelper {
    private const val TAG = "StorageUploadHelper"
    const val MAX_FILE_SIZE_BYTES = 20L * 1024L * 1024L // 20 MB
    const val MAX_VIDEO_SIZE_BYTES = 100L * 1024L * 1024L // 100 MB

    private val ALLOWED_MIME_PREFIXES = listOf("image/", "audio/", "video/")
    private val ALLOWED_EXACT_MIMES = setOf(
        "application/pdf",
        "application/json",
        "text/json",
        "text/csv",
        "text/comma-separated-values",
        "application/csv",
        "text/plain"
    )

    fun resolveAttachmentMeta(context: Context, uri: Uri, kind: AiAttachmentKind): AiAttachment {
        val resolver = context.contentResolver
        var displayName = uri.lastPathSegment?.substringAfterLast('/')?.take(120).orEmpty()
        var sizeBytes = 0L
        try {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        val n = c.getString(nameIdx)
                        if (!n.isNullOrBlank()) displayName = n.take(120)
                    }
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) {
                        sizeBytes = c.getLong(sizeIdx).coerceAtLeast(0L)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query attachment metadata: ${e.message}")
        }
        val detectedMime = resolver.getType(uri)?.lowercase()?.trim().orEmpty()
        val mimeType = when {
            detectedMime.isNotBlank() && detectedMime != "application/octet-stream" -> detectedMime
            else -> inferMimeFromName(displayName, kind)
        }
        if (displayName.isBlank()) {
            displayName = when (kind) {
                AiAttachmentKind.IMAGE -> "upload.jpg"
                AiAttachmentKind.AUDIO -> "upload.mp3"
                AiAttachmentKind.VIDEO -> "upload.mp4"
                AiAttachmentKind.DOCUMENT -> "upload.pdf"
            }
        }
        return AiAttachment(
            uri = uri,
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = sizeBytes,
            kind = kind
        )
    }

    private fun inferMimeFromName(name: String, kind: AiAttachmentKind): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "m4a" -> "audio/mp4"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "webm" -> "video/webm"
            "mkv" -> "video/x-matroska"
            "pdf" -> "application/pdf"
            "json" -> "application/json"
            "csv" -> "text/csv"
            else -> when (kind) {
                AiAttachmentKind.IMAGE -> "image/jpeg"
                AiAttachmentKind.AUDIO -> "audio/mpeg"
                AiAttachmentKind.VIDEO -> "video/mp4"
                AiAttachmentKind.DOCUMENT -> "application/pdf"
            }
        }
    }

    private fun isAllowedMime(mime: String): Boolean {
        val lower = mime.lowercase().trim()
        return ALLOWED_MIME_PREFIXES.any { lower.startsWith(it) } || lower in ALLOWED_EXACT_MIMES
    }

    private fun sanitizeSegment(raw: String, fallback: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9._-]+"), "_")
            .trim('_')
            .take(80)
        return cleaned.ifBlank { fallback }
    }

    suspend fun uploadAdminMedia(
        context: Context,
        attachment: AiAttachment,
        folder: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!isAllowedMime(attachment.mimeType)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Unsupported file type: ${attachment.mimeType}")
                )
            }
            if (attachment.sizeBytes > MAX_FILE_SIZE_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("File exceeds 20 MB limit. Please choose a smaller file.")
                )
            }
            val safeFolder = sanitizeSegment(folder, "general").replace(".", "_")
            val safeFileName = sanitizeSegment(attachment.displayName, "media_file")
            val storagePath = "admin_uploads/$safeFolder/${System.currentTimeMillis()}_$safeFileName"
            val ref = Firebase.storage.reference.child(storagePath)

            val metadata = StorageMetadata.Builder()
                .setContentType(attachment.mimeType)
                .build()

            val bytes = context.contentResolver.openInputStream(attachment.uri)?.use { stream ->
                val data = stream.readBytes()
                if (data.size.toLong() > MAX_FILE_SIZE_BYTES) {
                    return@withContext Result.failure(
                        IllegalArgumentException("File exceeds 20 MB limit. Please choose a smaller file.")
                    )
                }
                data
            } ?: return@withContext Result.failure(
                IllegalStateException("Could not open the selected file for upload.")
            )

            ref.putBytes(bytes, metadata).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            Log.e(TAG, "Firebase Storage upload failed", e)
            val userFriendly = when {
                "does not exist" in msg.lowercase() || "bucket" in msg.lowercase() || "object not found" in msg.lowercase() ->
                    "Firebase Storage is not enabled yet. Please enable Storage in the Firebase Console and apply storage.rules."
                "permission" in msg.lowercase() || "unauthorized" in msg.lowercase() || "403" in msg ->
                    "Upload denied by Firebase Storage rules. Sign in with your verified admin Google account and apply storage.rules."
                else -> e.localizedMessage ?: "Media upload failed."
            }
            Result.failure(IllegalStateException(userFriendly, e))
        }
    }

    /**
     * Streams a video (or large media) file directly to Firebase Storage using putFile()
     * so we never load 50–100 MB videos into RAM, reporting 0..100 upload progress.
     */
    suspend fun uploadVideoWithProgress(
        context: Context,
        uri: Uri,
        displayName: String,
        mimeType: String,
        folder: String = "videos",
        onProgress: (Int) -> Unit = {}
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolvedMime = mimeType.lowercase().trim()
                .takeIf { it.startsWith("video/") || it.startsWith("image/") }
                ?: inferMimeFromName(displayName, AiAttachmentKind.VIDEO)

            var sizeBytes = 0L
            try {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.SIZE)
                        if (idx >= 0 && !c.isNull(idx)) sizeBytes = c.getLong(idx).coerceAtLeast(0L)
                    }
                }
            } catch (_: Exception) {
            }
            if (sizeBytes > MAX_VIDEO_SIZE_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("Video exceeds 100 MB limit. Please compress or pick a shorter clip.")
                )
            }

            val safeFolder = sanitizeSegment(folder, "videos").replace(".", "_")
            val safeFileName = sanitizeSegment(displayName, "video_upload.mp4")
            val storagePath = "$safeFolder/${System.currentTimeMillis()}_$safeFileName"
            val ref = Firebase.storage.reference.child(storagePath)

            val metadata = StorageMetadata.Builder()
                .setContentType(resolvedMime)
                .build()

            onProgress(1)
            val uploadTask = ref.putFile(uri, metadata)
            uploadTask.addOnProgressListener { snap ->
                val total = snap.totalByteCount
                if (total > 0L) {
                    val pct = ((snap.bytesTransferred * 100L) / total).toInt().coerceIn(1, 99)
                    onProgress(pct)
                }
            }
            uploadTask.await()
            val downloadUrl = ref.downloadUrl.await().toString()
            onProgress(100)
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            Log.e(TAG, "Firebase Storage video upload failed", e)
            val userFriendly = when {
                "does not exist" in msg.lowercase() || "bucket" in msg.lowercase() || "object not found" in msg.lowercase() ->
                    "Firebase Storage is not enabled yet. Enable Storage in Firebase Console and deploy storage.rules."
                "permission" in msg.lowercase() || "unauthorized" in msg.lowercase() || "403" in msg ->
                    "Video upload denied by Storage rules. Sign in with your verified admin Google account and deploy storage.rules."
                else -> e.localizedMessage ?: "Video upload failed."
            }
            Result.failure(IllegalStateException(userFriendly, e))
        }
    }
}
