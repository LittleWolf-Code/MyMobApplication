package com.example.myapplication.classe

import android.R.string
import androidx.room.*

@Dao
interface BookDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Query("SELECT * FROM books")
    suspend fun getAllBooks(): List<BookEntity>

    @Query("SELECT * FROM books WHERE key = :key")
    suspend fun getBookByKey(key: String?): BookEntity?

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT COUNT(key) FROM books WHERE key = :bookKey")
    suspend fun isBookInFavorites(bookKey: String?): Int



}