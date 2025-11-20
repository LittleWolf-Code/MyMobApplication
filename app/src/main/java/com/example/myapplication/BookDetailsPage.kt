package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.myapplication.classe.coverImageUrl


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsPage(viewModel: MainViewModel) {
    val bookDetails by viewModel.bookDetails.collectAsStateWithLifecycle()
    val book by viewModel.book.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsState()


    val errorMessage by viewModel.errorMessage.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    viewModel.checkFavoriteStatus(book.key)


    Scaffold(
        topBar = {
            MyTopAppBar(book.title)
        }

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (!isLoading) {

                // 1. AFFICHAGE DE L'IMAGE DE COUVERTURE
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if(errorMessage.isNotEmpty()){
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
                    else {
                        AsyncImage(
                            model = book.coverImageUrl,
                            contentDescription = "Couverture du livre ${book.title}",
                            modifier = Modifier
                                .size(150.dp, 220.dp),
                            contentScale = ContentScale.Crop
                        )
                    }


                }
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        // 🟢 Action du bouton basée sur l'état
                        onClick = {
                            if (isFavorite) {
                                viewModel.DeleteFavorites(book) // Nouvelle fonction à implémenter
                            } else {
                                viewModel.addToFavorites(book)
                            }
                            viewModel.checkFavoriteStatus(book.key)

                        },
                        colors = if (isFavorite) ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ) else ButtonDefaults.buttonColors()
                    ) {

                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,

                            tint = if (isFavorite) Color.White else LocalContentColor.current
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        Text(if (isFavorite) "Enlever des favoris" else "Ajouter aux favoris")
                    }
                }



                Column {

                    val authors = book.author_name?.joinToString(separator = ", ") ?: "Auteur inconnu"
                    Text(text = "Auteur(s): $authors", style = MaterialTheme.typography.bodyMedium)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    val year = book.first_publish_year?.toString() ?: "Année N/A"
                    Text(text = "Première publication: $year")

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(text = "Personage :")
                    Spacer(modifier = Modifier.height(8.dp))
                    val subject_people = bookDetails.subject_people
                    val peopleNames = subject_people.joinToString(separator = ", ")
                    Text(text = peopleNames)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(text = "Lieu :")
                    Spacer(modifier = Modifier.height(8.dp))
                    val subject_places = bookDetails.subject_places
                    val lieuNames = subject_places.joinToString(separator = ", ")
                    Text(text = lieuNames)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Text(text = "Thème :")
                    Spacer(modifier = Modifier.height(8.dp))
                    val subject = bookDetails.subject_times
                    val subjectNames = subject.joinToString(separator = ", ")
                    Text(text = subjectNames)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))


                    Text(text = "Description")
                    Spacer(modifier = Modifier.height(8.dp))
                    val description = bookDetails.description.content
                    Text(text = description)

                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }


            } else {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
    }
}

