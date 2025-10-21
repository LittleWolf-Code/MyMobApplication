package com.example.myapplication.classe

import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    val numFound: Int,
    val docs: List<Book>

)