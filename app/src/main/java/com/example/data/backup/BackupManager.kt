package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupManager(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(BackupPayload::class.java).indent("  ")

    suspend fun writeToUri(uri: Uri, payload: BackupPayload): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val json = adapter.toJson(payload)
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("Could not open backup destination")
                stream.use { output ->
                    output.write(json.toByteArray(Charsets.UTF_8))
                    output.flush()
                }
            }
        }

    suspend fun readFromUri(uri: Uri): Result<BackupPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri)
                    ?: error("Could not open backup file")
                val json = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                adapter.fromJson(json) ?: error("Backup file is empty or invalid")
            }
        }
}
