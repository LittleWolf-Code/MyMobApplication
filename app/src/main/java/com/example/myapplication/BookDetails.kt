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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetails(viewModel: MainViewModel) {
    val bookDetails by viewModel.bookDetails.collectAsStateWithLifecycle()

    // Données simulées (remplacez ceci par le résultat de votre appel d'API)
    val detailsChargees = true
    val livreDetails = mapOf(
        "Titre" to bookDetails.title,
        "Auteur" to bookDetails.author_name,
        "Date de parution" to bookDetails.first_publish_year,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(bookDetails.title ) },
            )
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
                        model = bookDetails.coverImageUrl,
                        contentDescription = "Couverture du livre ${livreDetails["Titre"]}",
                        modifier = Modifier
                            .size(150.dp, 220.dp), // Taille plus grande pour les détails
                        contentScale = ContentScale.Crop
                    )


                }
                Spacer(modifier = Modifier.height(32.dp))

                val authors = bookDetails.author_name?.joinToString() ?: "Auteur inconnu"
                Text(text = "Auteur(s): $authors", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(32.dp))

                val year = bookDetails.first_publish_year?.toString() ?: "Année N/A"
                Text(text = "Première publication: $year", style = MaterialTheme.typography.bodySmall)


            } else {
                // Affichage pendant le chargement
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
    }
}

// Composant utilitaire pour afficher une ligne du résumé
@Composable
fun ResumeItem(label: String, content: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label :",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Divider(modifier = Modifier.padding(vertical = 4.dp))
    }
}