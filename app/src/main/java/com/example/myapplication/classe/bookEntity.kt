package com.example.myapplication.classe

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val authors: String?,
    val year: Int?,
    val cover_i: Int?,
    val key: String?
)

fun BookEntity.toBook(): Book {
    return Book(
        title = this.title,
        author_name = this.authors?.split(", "),
        first_publish_year = this.year,
        cover_i = this.cover_i,
        key = this.key
    )
}

val BookEntity.coverImageUrl: String?
    get() {
        // 1. Priorité à l'ID NUMÉRIQUE DE COUVERTURE (cover_i)
        if (this.cover_i != null) {
            // Utilise l'ID numérique de la couverture (taille moyenne 'M')
            return "https://covers.openlibrary.org/b/id/${this.cover_i}-M.jpg"
        }
        // Rien trouvé
        return null
    }