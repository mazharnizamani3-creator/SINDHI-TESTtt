package com.example.teachersstudio.export

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

object TeacherImageExporter {
    fun saveBitmapToCache(context: Context, bitmap: Bitmap, title: String): Result<File> {
        return try {
            val dir = File(context.cacheDir, "teacher_exports").apply { mkdirs() }
            val safe = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(40)
                .ifBlank { "diagram" }
            val file = File(dir, "${safe}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
