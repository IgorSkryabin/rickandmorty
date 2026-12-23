package com.example.rickandmorty.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.rickandmorty.ui.CharsViewModel
import com.example.rickandmorty.ui.screens.characterInfo.CharInfoDest
import com.example.rickandmorty.ui.screens.characterInfo.CharacterInfo
import com.example.rickandmorty.ui.screens.charactersList.CharactersList
import com.example.rickandmorty.ui.screens.charactersList.CharsListDest
import com.example.rickandmorty.ui.theme.RickAndMortyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortyTheme {
                RickAndMortyNavHost()
            }
        }
    }
}

@Composable
fun RickAndMortyNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = CharsListDest) {
        composable<CharsListDest> { backStackEntry ->
            val charsViewModel: CharsViewModel = hiltViewModel(backStackEntry)
            CharactersList(
                charsViewModel = charsViewModel,
                onNavigateToCharInfo = { charId ->
                    navController.navigate(
                        route = CharInfoDest(charId),
                    )
                }
            )
        }
        composable<CharInfoDest> { backStackEntry ->
            val charInfoDest = backStackEntry.toRoute<CharInfoDest>()
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry<CharsListDest>()
            }
            val charsViewModel: CharsViewModel = hiltViewModel(parentEntry)
            CharacterInfo(
                charId = charInfoDest.charId,
                charsViewModel = charsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
