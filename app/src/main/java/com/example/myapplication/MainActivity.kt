package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.room.Room
import com.example.myapplication.classe.AppDatabase
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.MyApplicationTheme

class MenuPage(val name: String = "MenuPage") // menu page
class RecherchePage(val name: String = "Recherche") //
class DetailsPage(val name : String = "Details") //
class LecturePage(val name: String = "Lecture") //
class FavoriPage(val name: String = "Favori") // favori


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "books.db"
        )
            .fallbackToDestructiveMigration()
            .build()

        val dao = database.bookDao()

        val factory = MainViewModelFactory(dao)
        val viewmodel: MainViewModel by viewModels { factory }


        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val backStack= remember { mutableStateListOf<Any>(MenuPage()) }
                    NavDisplay(
                        backStack = backStack,
                        entryProvider = entryProvider {
                            entry<MenuPage>{
                                Menu_principal(
                                    recherche = {backStack.add(RecherchePage())},

                                    favori = {backStack.add(FavoriPage())}
                                )
                            }
                            entry<RecherchePage>{
                                Recherche(
                                    Details = {backStack.add(DetailsPage())},
                                    viewmodel
                                )
                            }
                            entry<DetailsPage> {BookDetailsPage(viewmodel)}
                            entry<LecturePage>{Lecture()}
                            entry<FavoriPage> {Favori(Details = {backStack.add(DetailsPage())},viewmodel) }

                        }
                    )

                }
            }
        }
    }
}