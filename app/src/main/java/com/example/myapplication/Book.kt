package com.example.myapplication

import kotlinx.serialization.Serializable

@Serializable
data class OpenLibraryResponse(
    val numFound: Int,
    val docs: List<Book>
)


@Serializable
data class Book(
    val title: String ,
    val author_name: List<String>? = null,
    val first_publish_year: Int? = null,
    val key: String ?= null,
    val cover_i: Int? = null
)

data class BookDetailsModel(
    val title: String,
    val author_name: List<String>? = null,
    val first_publish_year: Int? = null,
    val key: String ?= null,
    val cover_i: Int? = null,
    val description: String, // Peut être un objet ou une simple chaîne
    val subjects: List<String>? = null,
    val subjectsPlaces: List<String>? = null, // Thèmes
    val subjectsPeople: List<String>? = null,
    val numPAge : Int ?=null

)

val Book.coverImageUrl: String?
    get() {
        // 1. Priorité à l'ID NUMÉRIQUE DE COUVERTURE (cover_i)
        if (this.cover_i != null) {
            // Utilise l'ID numérique de la couverture (taille moyenne 'M')
            return "https://covers.openlibrary.org/b/id/${this.cover_i}-M.jpg"
        }
        // Rien trouvé
        return null
    }

val Book.getTheme : List<String>?
    get(){
        return null
    }