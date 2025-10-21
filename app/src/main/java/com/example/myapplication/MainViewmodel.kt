package com.example.myapplication



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.classe.Book
import com.example.myapplication.classe.BookDetails
import com.example.myapplication.classe.coverImageUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel: ViewModel() {
    private val repository = MonRepository()


    private val _books = MutableStateFlow<List<Book>>(emptyList())

    val books = _books

    val book = MutableStateFlow<Book>(Book(""))
    val bookDetails = MutableStateFlow<BookDetails>(BookDetails())


    val isLoading = MutableStateFlow(false)

    private val _numFound = MutableStateFlow(0)
    val numFound: StateFlow<Int> = _numFound

    fun search(query: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = repository.searchBooks(query)


                _books.value = response.docs
                _numFound.value = response.numFound

            } catch (e: Exception) {
                println("ERREUR D'EXTRACTION DE LIVRES: ${e.message}")
                _books.value = emptyList()
                _numFound.value = 0 // Réinitialiser en cas d'erreur
            } finally {
                isLoading.value = false
            }
        }
    }


    fun loadBookDetails(book: Book) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                bookDetails.value = repository.searchBookDetails(book)

            } catch (e: Exception) {
                println("ERREUR D'EXTRACTION DU DETAIL DU LIVRE: ${e.message}")
                bookDetails.value = BookDetails()
                _numFound.value = 0 // Réinitialiser en cas d'erreur
            } finally {
                isLoading.value = false
            }
        }

    }

    fun setBook(livre : Book ) { book.value = livre}

}