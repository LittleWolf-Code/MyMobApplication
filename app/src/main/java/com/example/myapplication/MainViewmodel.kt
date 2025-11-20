package com.example.myapplication



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.myapplication.classe.AppDatabase
import com.example.myapplication.classe.Book
import com.example.myapplication.classe.BookDao
import com.example.myapplication.classe.BookDetails
import com.example.myapplication.classe.BookEntity
import com.example.myapplication.classe.coverImageUrl
import com.example.myapplication.classe.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode

class MainViewModel(private val bookDao: BookDao) : ViewModel() {
    private val repository = MonRepository()


    private val _books = MutableStateFlow<List<Book>>(emptyList())

    val books = _books

    val book = MutableStateFlow<Book>(Book(""))
    val bookDetails = MutableStateFlow<BookDetails>(BookDetails())

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    fun clearError() {
        _errorMessage.value = ""
    }



    val isLoading = MutableStateFlow(false)

    private val _numFound = MutableStateFlow(0)
    val numFound: StateFlow<Int> = _numFound

    fun search(query: String) {
        viewModelScope.launch {
            isLoading.value = true
            clearError()
            try {
                val response = repository.searchBooks(query)


                _books.value = response.docs
                _numFound.value = response.numFound

            } catch (e: Exception) {

                println("ERREUR D'EXTRACTION DE LIVRES: ${e.message}")
                _errorMessage.value = "Erreur d'extraction de livres: ${e.message}"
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
            clearError()
            try {
                bookDetails.value = repository.searchBookDetails(book)

            } catch (e: Exception) {
                println("ERREUR D'EXTRACTION DU DETAIL DU LIVRE: ${e.message}")
                _errorMessage.value = "Erreur d'extraction de livres: ${e.message}"
                bookDetails.value = BookDetails()
                _numFound.value = 0 // Réinitialiser en cas d'erreur
            } finally {
                isLoading.value = false
            }
        }

    }

    fun setBook(livre : Book ) { book.value = livre}

    // ----- FAVORIS (Room) -----
    fun addToFavorites(book: Book) {
        print("add")
        viewModelScope.launch(Dispatchers.IO) {
            print("add")
            bookDao.insertBook(book.toEntity())
            checkFavoriteStatus(book.key)
        }
    }
    fun deleteFavorites(book: Book) {
        viewModelScope.launch {
            try {
                // 1. Récupération de l'entité (doit être suspend)
                val bookEntity = bookDao.getBookByKey(book.key)

                // 2. Vérification de la nullité et suppression
                if (bookEntity != null) {
                    // Suppression uniquement si l'entité existe
                    bookDao.deleteBook(bookEntity)

                    // 3. Mise à jour de l'état APRÈS la suppression
                    checkFavoriteStatus(book.key)
                } else {
                    // Gérer le cas où le livre n'est pas dans la base de données (déjà supprimé ?)
                    println("Avertissement: Le livre avec la clé ${book.key} n'a pas été trouvé pour la suppression.")
                    // Mettre à jour l'état au cas où
                    checkFavoriteStatus(book.key)
                }


            } catch (e: Exception) {
                println("Erreur lors de la suppression du favori: ${e.message}")
                // Optionnel : Afficher un message d'erreur à l'utilisateur
            }
        }
    }

    fun getFavorites(): StateFlow<List<BookEntity>> {
        val flow = MutableStateFlow<List<BookEntity>>(emptyList())
        viewModelScope.launch(Dispatchers.IO) {
            flow.value = bookDao.getAllBooks()
        }
        return flow
    }

    fun checkFavoriteStatus(bookKey: String?) { // Utiliser la clé (key) du livre est plus efficace
        // Lance une coroutine pour exécuter l'opération d'E/S (Input/Output)
        viewModelScope.launch {
            // Appelle la méthode du Repository
            val status = bookDao.isBookInFavorites(bookKey)
            val isFavorite = status > 0
            // Met à jour l'état observable
            _isFavorite.value = isFavorite
        }
    }
}


