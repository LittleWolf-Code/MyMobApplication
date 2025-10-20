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

    private val _bookDetails = MutableStateFlow<BookDetailsView?>(null)
    val bookDetails: StateFlow<BookDetailsView?> = _bookDetails.asStateFlow()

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

    // Dans votre MainViewModel ou DetailsViewModel

    private val _bookDetails = MutableStateFlow<BookDetailsView?>(null)
    val bookDetails: StateFlow<BookDetailsView?> = _bookDetails.asStateFlow()

    // Cette fonction est appelée lors du clic sur le livre
    fun loadBookDetails(book: Book) {
        // 1. Démarrage : Mapping des champs de base du Book
        val initialDetails = BookDetailsView(
            title = book.title ?: "Titre Inconnu",
            authorNames = book.author_name.orEmpty(),
            firstPublishYear = book.first_publish_year,
            coverImageUrl = book.coverImageUrl,
            // Tous les champs de détails sont nulls au départ
        )
        _bookDetails.value = initialDetails

        // 2. Préparation de l'ID pour l'appel API
        val workKey = book.key?.substringAfterLast("/") ?: return // Ne pas continuer si pas de clé

        viewModelScope.launch {
            try {
                // 3. Appel API pour les détails (Synopsis, Subjects)
                val detailResponse = apiService.fetchWorkDetails(workKey) // Doit retourner un objet désérialisé

                // 4. Appel API pour la notation (si nécessaire)
                // val ratingResponse = apiService.fetchRatings(workKey)

                // 5. Mise à jour de l'objet BookDetailsView
                _bookDetails.value = initialDetails.copy(
                    description = (detailResponse.description as? String) ?: detailResponse.description?.value, // Gérer les formats de description variés
                    subjects = detailResponse.subjects,
                    // Si l'API renvoie des champs pour Place/People, les mettre ici
                    // subjectsPlaces = detailResponse.subject_places,
                    // subjectsPeople = detailResponse.subject_people,
                    // rating = ratingResponse.summary.average
                )

            } catch (e: Exception) {
                // Gérer l'erreur
            }
        }
    }

}