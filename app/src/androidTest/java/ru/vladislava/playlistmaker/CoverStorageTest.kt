package ru.kater1nart.playlistmaker
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Test
import org.junit.Assert.*
import ru.kater1nart.playlistmaker.data.database.*
import ru.kater1nart.playlistmaker.data.files.LocalCoverImageImporter
import java.io.File
class CoverStorageTest {
    @Test fun discardDeletesDraftButKeepsCoverReferencedBySavedPlaylist() = runBlocking {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build()
        val source=File(context.cacheDir,"cleanup-source.png")
        val bitmap=Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888)
        source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) };bitmap.recycle()
        try {
            val importer=LocalCoverImageImporter(context,db)
            withContext(Dispatchers.IO) {
                val draft=importer.importImage(Uri.fromFile(source).toString())
                val draftFile=File(Uri.parse(draft).path!!)
                assertTrue(draftFile.exists());importer.discardImage(draft);assertFalse(draftFile.exists())
                val saved=importer.importImage(Uri.fromFile(source).toString())
                val savedFile=File(Uri.parse(saved).path!!)
                db.libraryDao().insertPlaylist(PlaylistEntity(name="Saved",description="",coverImageUri=saved))
                importer.discardImage(saved)
                assertTrue("A committed playlist must keep its cover",savedFile.exists())
                savedFile.delete()
                importer.discardImage(Uri.fromFile(source).toString())
                assertTrue("Never delete a file outside covers directory",source.exists())
            }
        } finally { source.delete();db.close() }
    }
}
