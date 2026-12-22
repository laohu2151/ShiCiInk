package com.laohu2151.shici.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class PoemRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun loadPoems(): List<Poem> = withContext(Dispatchers.IO) {
        val raw = context.assets.open("poems.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<Poem>>(raw)
    }
}
