package com.laohu2151.shici.data

import kotlinx.serialization.Serializable

@Serializable
data class Poem(
    val id: Int,
    val volume: String,
    val category: String,
    val poem: String,
    val vernacular: String,
    val author: String,
    val title: String,
    val theme: String
)
