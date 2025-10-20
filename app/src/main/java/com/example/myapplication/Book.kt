package com.example.myapplication

import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    val numFound: Int,
    val docs: List<Book>
)


@Serializable
data class Book(
    val title: String,
    val author_name: List<String>? = null,
    val first_publish_year: Int? = null,
    val key: String // Contient l'OLID sous forme /books/OL...
)


val Book.coverImageUrl: String
    get() {
        // Extraction de l'OLID (ex: /books/OL1234567M -> OL1234567M)
        val olid = this.key.substringAfter("/books/")

        // Construction de l'URL pour une image de taille moyenne (M)
        return "https://covers.openlibrary.org/b/olid/$olid-M.jpg"
    }