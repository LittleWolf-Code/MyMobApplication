package com.example.myapplication

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myapplication.classe.BookEntity
import com.example.myapplication.classe.coverImageUrl
import com.example.myapplication.classe.toBook

@Composable
fun Favori(Details : ()-> Unit, viewModel: MainViewModel) {

    val favorisFlow = remember { viewModel.getFavorites() }
    val favoris by favorisFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            MyTopAppBar(title = "Favoris")
        }
    ) { paddingValues ->

        if (favoris.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Aucun livre en favori 😊")
            }
        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                items(favoris) { entity ->

                    FavoriItem(
                        book = entity,
                        onClick = {
                            // 🔥 STEP 1 : Transformer BookEntity -> Book
                            val book = entity.toBook()

                            viewModel.loadBookDetails(book)
                            viewModel.setBook(book)

                            // 🔥 STEP 4 : Ouvrir page Details
                            Details()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriItem(book: BookEntity, onClick: () -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },   // 🔥 AJOUT DU CLIC
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = book.coverImageUrl,
                contentDescription = "Couverture livre",
                modifier = Modifier.size(70.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                if (!book.authors.isNullOrEmpty()) {
                    Text(book.authors, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}