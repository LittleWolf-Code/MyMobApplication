package com.example.myapplication



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.launch

class MainViewModel: ViewModel() {
    private val repository = MonRepository()


    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books
    val bookDetails = MutableStateFlow<Book>(Book(""))

    val isLoading = MutableStateFlow(false)

    private val _numFound = MutableStateFlow(0)
    val numFound: StateFlow<Int> = _numFound

    fun search(query: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = repository.searchBooks(query) // <-- Le repository doit retourner la RESPONSE complète

                // Mise à jour de l'état :
                _books.value = response.docs // Mise à jour de la liste
                _numFound.value = response.numFound // Mise à jour du nombre total

            } catch (e: Exception) {
                println("ERREUR D'EXTRACTION DE LIVRES: ${e.message}")
                _books.value = emptyList()
                _numFound.value = 0 // Réinitialiser en cas d'erreur
            } finally {
                isLoading.value = false
            }
        }
    }

    fun SetbookDetails( Book : Book){
        bookDetails.value = Book
    }

}