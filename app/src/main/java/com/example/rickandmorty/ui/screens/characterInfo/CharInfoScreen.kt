package com.example.rickandmorty.ui.screens.characterInfo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.rickandmorty.R
import com.example.rickandmorty.ui.CharsViewModel
import com.example.rickandmorty.ui.ModelUI
import com.example.rickandmorty.ui.UIState
import com.example.rickandmorty.common.aChar
import com.example.rickandmorty.ui.theme.RickAndMortyTheme
import com.example.rickandmorty.ui.theme.getSchwiftyFont
import com.example.rickandmorty.ui.theme.tahomaFont
import java.io.File

@Composable
fun CharacterInfo(
    charId: Int?,
    charsViewModel: CharsViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by charsViewModel.unfilteredState.collectAsStateWithLifecycle()
    val charsList = (uiState as? UIState.Success)?.models ?: emptyList()
    val charModel = charsList.find { it.id == charId }
    if (charModel != null) {
        CharacterInfoScreen(charModel, onNavigateBack)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterInfoScreen(
    charModel: ModelUI = aChar,
    onNavigateBack: () -> Unit = {},
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = colorResource(R.color.white)
                        )
                    }
                },
                title = {
                    Text(
                        stringResource(R.string.app_name),
                        fontFamily = getSchwiftyFont
                    )
                },
                colors = topAppBarColors(
                    containerColor = colorResource(R.color.greenVeryDark),
                    titleContentColor = colorResource(R.color.white),
                )
            )
        },
        containerColor = colorResource(R.color.greenVeryDark),
    ) { innerPadding ->
        Row(Modifier
            .padding(innerPadding)
            .fillMaxWidth()
        ) {

            val textColor = colorResource(R.color.white)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (LocalInspectionMode.current) {
                    Image(
                        painter = painterResource(R.drawable.rick_and_morty_prev),
                        contentDescription = "This is ${charModel.name}",
                        modifier = Modifier.width(180.dp)
                    )
                } else {
                    val localFile = File(LocalContext.current.filesDir, "${charModel.id}.jpg")
                    AsyncImage(
                        model = if (localFile.exists()) localFile else charModel.image,
                        contentDescription = "This is ${charModel.name}",
                        modifier = Modifier.width(180.dp),
                        contentScale = ContentScale.FillWidth
                    )
                }
                Text(
                    "${charModel.name}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.align(Alignment.CenterVertically).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val textAlignCenter = TextAlign.Center
                Text(
                    "Status: \n ${charModel.status}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    textAlign = textAlignCenter
                )
                Text(
                    "Species: \n ${charModel.species}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    textAlign = textAlignCenter
                )
                Text(
                    "Gender: \n ${charModel.gender}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    textAlign = textAlignCenter
                )
                Text(
                    "Origin: \n ${charModel.origin?.name}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    textAlign = textAlignCenter
                )
                Text(
                    "Location: \n ${charModel.location?.name}",
                    color = textColor,
                    fontFamily = tahomaFont,
                    textAlign = textAlignCenter
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CharacterInfoScreenPreview() {
    RickAndMortyTheme {
        CharacterInfoScreen()
    }
}