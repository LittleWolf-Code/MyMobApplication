package com.example.myapplication

import com.example.myapplication.classe.Book
import com.example.myapplication.classe.BookDetails
import com.example.myapplication.classe.OpenLibraryResponse
import com.example.myapplication.classe.getDetailURL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class MonRepository {

    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun searchBooks(query: String): OpenLibraryResponse {
        val url = "https://openlibrary.org/search.json"

        return client.get(url) {
            parameter("q", query)
        }.body<OpenLibraryResponse>()
    }

    suspend fun searchBookDetails(book : Book) : BookDetails {
        val url = book.getDetailURL
        println(url)
        return client.get(url).body<BookDetails>()
    }

}