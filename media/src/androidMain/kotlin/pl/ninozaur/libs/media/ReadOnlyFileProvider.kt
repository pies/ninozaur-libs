package pl.ninozaur.libs.media

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.FileNotFoundException

/**
 * A content provider that only opens files for reading: Android Auto and the system's media
 * controls load artwork through content URIs and can't read the app's own files or the web.
 * Subclasses say which file a URI is ([open]); throw FileNotFoundException for none.
 */
abstract class ReadOnlyFileProvider : ContentProvider() {
  abstract fun open(uri: Uri): ParcelFileDescriptor

  override fun onCreate() = true

  override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
    if (mode != "r") throw SecurityException("Read only")
    return open(uri)
  }

  override fun getType(uri: Uri) = "image/*"
  override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor? = null
  override fun insert(uri: Uri, values: ContentValues?): Uri? = null
  override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
  override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0

  protected fun notFound(): Nothing = throw FileNotFoundException()
}
