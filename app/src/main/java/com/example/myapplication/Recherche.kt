package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale // Importez ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.classe.Book
import com.example.myapplication.classe.coverImageUrl


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Recherche( Details : ()-> Unit, viewModel: MainViewModel) {
    var searchText by remember { mutableStateOf("") }
    val books by viewModel.books.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val numFound by viewModel.numFound.collectAsState()

    val errorMessage by viewModel.errorMessage.collectAsState()


    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Recherche de Livres") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Section de Recherche avec le bouton de filtre
            SearchSection(
                searchText = searchText,
                onSearchTextChanged = { searchText = it },
                onSearchClicked = { viewModel.search(searchText) },
                isEnabled = !isLoading,

                // NOUVEAU : Passage de l'état et du toggle
                filtersVisible = false,
                onToggleFilters = {}
            )

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                // Afficher l'erreur en rouge pour la visibilité
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // Ajouter un message d'encouragement supplémentaire
                Text(
                    text = "Veuillez vérifier votre connexion ou réessayer.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }



            if (numFound > 0 && !isLoading) {
                Text(
                    text = "$numFound résultats trouvés au total.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Affichage du chargement ou de la liste
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                BookList(
                    books = books,
                    // NOUVEAU : Passe l'action de navigation
                    onBookClick = { book ->
                        viewModel.loadBookDetails(book)
                        viewModel.setBook(book)
                        Details()
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSection(
    searchText: String,
    onSearchTextChanged: (String) -> Unit,
    onSearchClicked: () -> Unit,
    isEnabled: Boolean,
    // NOUVEAU : paramètres pour la gestion du filtre
    filtersVisible: Boolean,
    onToggleFilters: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ligne pour le champ de texte et le bouton de filtre
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Champ de texte (prend la majeure partie de l'espace)
            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchTextChanged,
                label = { Text("Titre, Auteur ou Sujet...") },
                modifier = Modifier.weight(1f) // Prend tout l'espace restant
            )

            // Bouton pour afficher/masquer les filtres
            IconButton(onClick = onToggleFilters) {
                Icon(
                    // Utilise une icône différente selon l'état
                    imageVector = if (filtersVisible)
                        Icons.Filled.KeyboardArrowUp // Icône 'Fermer'
                    else
                        Icons.Filled.Menu, // Icône 'Filtre'
                    contentDescription = if (filtersVisible)
                        "Masquer les filtres"
                    else
                        "Afficher les filtres"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSearchClicked,
            enabled = isEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Rechercher")
        }
    }
}



@Composable
fun BookList(books: List<Book>, onBookClick: (Book) -> Unit) { // AJOUT : onBookClick
    if (books.isEmpty()) {
        Text("Aucun résultat trouvé. Lancez une recherche !")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(books) { book ->
            BookItem(book = book, onBookClick = onBookClick) // PASSAGE DE LA FONCTION
        }
    }
}



@Composable
fun BookItem(book: Book, onBookClick: (Book) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onBookClick(book) }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = book.coverImageUrl,
                contentDescription = "Couverture de ${book.title}",
                modifier = Modifier
                    .size(64.dp, 96.dp)
                    .padding(end = 16.dp),
                contentScale = ContentScale.Crop
            )

            Column {
                Text(text = book.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                val authors = book.author_name?.joinToString() ?: "Auteur inconnu"
                Text(text = "Auteur(s): $authors", style = MaterialTheme.typography.bodyMedium)

                val year = book.first_publish_year?.toString() ?: "Année N/A"
                Text(text = "Première publication: $year", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}