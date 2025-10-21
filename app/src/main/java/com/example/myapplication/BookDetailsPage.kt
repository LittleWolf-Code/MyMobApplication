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

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.myapplication.classe.coverImageUrl


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsPage(viewModel: MainViewModel) {
    val bookDetails by viewModel.bookDetails.collectAsStateWithLifecycle()
    val book by viewModel.book.collectAsStateWithLifecycle()

    val detailsChargees = true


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

            if (detailsChargees) {

                // 1. AFFICHAGE DE L'IMAGE DE COUVERTURE
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = book.coverImageUrl,
                        contentDescription = "Couverture du livre ${book.title}",
                        modifier = Modifier
                            .size(150.dp, 220.dp),
                        contentScale = ContentScale.Crop
                    )


                }
                Spacer(modifier = Modifier.height(32.dp))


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

