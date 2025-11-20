package com.example.myapplication.classe

import kotlinx.serialization.Serializable


@Serializable
data class Book(
    val title: String ,
    val author_name: List<String>? = null,
    val first_publish_year: Int? = null,
    val key: String? = null,
    val cover_i: Int? = null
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

val Book.getDetailURL : String
    get(){
        return "https://openlibrary.org${this.key}.json"
    }

fun Book.toEntity(): BookEntity {
    return BookEntity(
        title = this.title,
        authors = this.author_name?.joinToString(", "),
        year = this.first_publish_year,
        cover_i = this.cover_i,
        key = this.key
    )
}
