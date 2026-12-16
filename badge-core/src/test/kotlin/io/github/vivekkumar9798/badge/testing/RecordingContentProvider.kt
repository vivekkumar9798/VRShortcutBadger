package io.github.vivekkumar9798.badge.testing

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

internal class RecordingContentProvider(
    private val accepts: Boolean = true,
    private val existingRows: Int = 0,
    private val failure: RuntimeException? = null,
) : ContentProvider() {
    data class Call(val method: String, val extras: Bundle?)

    val calls = mutableListOf<Call>()
    val inserts = mutableListOf<Pair<Uri, ContentValues>>()
    val updates = mutableListOf<Pair<Uri, ContentValues>>()

    override fun onCreate() = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        failure?.let { throw it }
        calls += Call(method, extras)
        return if (accepts) Bundle() else null
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        failure?.let { throw it }
        inserts += uri to ContentValues(values)
        return uri.takeIf { accepts }
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        failure?.let { throw it }
        updates += uri to ContentValues(values)
        return existingRows
    }

    override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun getType(uri: Uri): String? = null
}
