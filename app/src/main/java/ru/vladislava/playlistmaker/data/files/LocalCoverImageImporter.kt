package ru.kater1nart.playlistmaker.data.files

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.IOException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import ru.kater1nart.playlistmaker.domain.api.CoverImageImporter

class LocalCoverImageImporter(private val context: Context, private val database: ru.kater1nart.playlistmaker.data.database.AppDatabase) : CoverImageImporter {
    override suspend fun importImage(sourceUri: String): String {
        val directory = File(context.filesDir, "covers").apply { mkdirs() }
        val target = File.createTempFile("cover-", ".image", directory)
        try {
            val input = context.contentResolver.openInputStream(Uri.parse(sourceUri))
                ?: throw IOException("Cannot open image")
            input.use { source ->
                target.outputStream().use { destination ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > 20L * 1024 * 1024) throw IOException("Image exceeds 20 MiB")
                        destination.write(buffer, 0, count)
                    }
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(target.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Invalid image")
            return Uri.fromFile(target).toString()
        } catch (failure: Exception) {
            target.delete()
            throw failure
        }
    }
    override suspend fun discardImage(localUri: String) {
        val uri = Uri.parse(localUri)
        if (uri.scheme != "file") return
        val directory = File(context.filesDir, "covers").canonicalFile
        val file = uri.path?.let(::File)?.canonicalFile ?: return
        if (file.parentFile == directory && !database.libraryDao().isCoverReferenced(localUri)) file.delete()
    }

}
