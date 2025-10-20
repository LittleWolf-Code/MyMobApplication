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
    val key: String, // Contient l'OLID sous forme /books/OL...
    val cover_i: Int? = null
)


val Book.coverImageUrl: String?
    get() {
        // 1. Priorité à l'ID NUMÉRIQUE DE COUVERTURE (cover_i)
        if (this.cover_i != null) {
            // Utilise l'ID numérique de la couverture (taille moyenne 'M')
            return "https://covers.openlibrary.org/b/id/${this.cover_i}-M.jpg"
        }

        // 2. Fallback sur l'OLID de la clé (méthode précédente)
        if (this.key.isNotBlank() && this.key.startsWith("/books/")) {
            val olid = this.key.substringAfter("/books/")
            return "https://covers.openlibrary.org/b/olid/$olid-M.jpg"
        }

        // Rien trouvé
        return null
    }