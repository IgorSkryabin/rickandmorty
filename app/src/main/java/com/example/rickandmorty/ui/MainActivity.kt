package com.example.rickandmorty.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.rickandmorty.R
import com.example.rickandmorty.ui.theme.RickAndMortyTheme
import com.example.rickandmorty.viewModels.CharsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable
import java.io.File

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

val getSchwiftyFont = FontFamily(Font(R.font.get_schwifty))
val tahomaFont = FontFamily(Font(R.font.tahoma))
val causeFont = FontFamily(Font(R.font.cause))


@Serializable
object CharsListDest
@Serializable
data class CharInfoDest(val charId: Int? = null)

private val aChar =
    ModelUI(
        0,
        "name of character",
        "status",
        "speciesspecies species",
        "type",
        "gender",
        OriginUI("Earth (Replacement Dimension)", "url"),
        LocationUI("location", "url"),
        "image",
        listOf(),
        "url",
        "created"
    )

@Composable
fun RickAndMortyNavHost() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = CharsListDest) {
        composable<CharsListDest> { backStackEntry ->
            val charsViewModel: CharsViewModel = hiltViewModel(backStackEntry)
            CharactersList(
                charsViewModel = charsViewModel,
                onNavigateToCharInfo = { charId -> navController.navigate(
                    route = CharInfoDest(charId),
                ) }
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

@Composable
fun CharactersList(
    charsViewModel: CharsViewModel,
    onNavigateToCharInfo: (charId: Int?) -> Unit = {}
) {
    val uiState by charsViewModel.state.collectAsStateWithLifecycle()
    val unfilteredUiState by charsViewModel.unfilteredState.collectAsStateWithLifecycle()
    val isRefreshing by charsViewModel.isRefreshing.collectAsStateWithLifecycle()
    val currentFilters by charsViewModel.selectedFilters.collectAsStateWithLifecycle()

    CharactersListScreen(
        uiState = uiState,
        unfilteredUiState = unfilteredUiState,
        isRefreshing = isRefreshing,
        onRefresh = { charsViewModel.onRefresh() },
        onSearch = { charsViewModel.searchByTextField(it) },
        onNavigateToCharInfo = onNavigateToCharInfo,
        onFilter = { type, value ->
            when (type) {
                "Status" -> charsViewModel.setStatusFilter(value)
                "Gender" -> charsViewModel.setGenderFilter(value)
                "Species" -> charsViewModel.setSpeciesFilter(value)
                "Origin" -> charsViewModel.setOriginFilter(value)
                "Location" -> charsViewModel.setLocationFilter(value)
            }
        },
        onClearFilters = { charsViewModel.clearFilters() },
        currentFilters = currentFilters
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CharactersListScreen(
    uiState: UiState = UiState.Success(listOf(aChar, aChar, aChar, aChar, aChar, aChar)),
    unfilteredUiState: UiState = UiState.Success(listOf(aChar, aChar, aChar, aChar, aChar, aChar)),
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    onNavigateToCharInfo: (charId: Int?) -> Unit = {},
    onFilter: (String, String?) -> Unit = { _, _ -> },
    onClearFilters: () -> Unit = {},
    currentFilters: Map<String, String?> = emptyMap()
) {
    var showFilters by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = topAppBarColors(
                    containerColor = colorResource(R.color.greenVeryDark),
                    titleContentColor = colorResource(R.color.white),
                ),
                title = {
                    Text(stringResource(R.string.app_name), fontFamily = getSchwiftyFont)
                }
            )
        },
        containerColor = colorResource(R.color.greenVeryDark),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFilters = true },
                containerColor = colorResource(R.color.greenDarkEmerald),
                shape = CircleShape
            ) {
                Icon(painterResource(R.drawable.ic_menu), contentDescription = "Filters", tint = Color.White)
            }
        },
    ) { innerPadding ->
        if (showFilters) {
            FilterBottomSheet(
                currentFilters = currentFilters,
                onFilterSelected = onFilter,
                onClearFilters = onClearFilters,
                onDismiss = { showFilters = false },
                unfilteredUiState = unfilteredUiState,
            )
        }
        Column(
            modifier = Modifier.padding(innerPadding),
        ) {
            var textFieldValue by remember { mutableStateOf("") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = textFieldValue,
                    onValueChange = { textFieldValue = it },
                    label = { Text(
                        text = "Search",
                        color = Color.White,
                        fontFamily = tahomaFont
                    ) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colorResource(R.color.greenVeryDark),
                        unfocusedContainerColor = colorResource(R.color.greenVeryDark),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                IconButton(onClick = { onSearch(textFieldValue) }) {
                    Icon(
                        painterResource(R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = Color.White
                    )
                }
            }
            val pullRefreshState = rememberPullRefreshState(
                refreshing = isRefreshing,
                onRefresh = onRefresh
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pullRefresh(pullRefreshState),
                contentAlignment = Alignment.Center
            ) {
                when (uiState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(color = Color.Green)
                    }
                    is UiState.Error -> {
                        Row(Modifier.padding(horizontal = 5.dp)) {
                            Text(
                                text = uiState.message,
                                color = Color.White,
                                fontFamily = tahomaFont,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    is UiState.Success -> {
                        val charsList = uiState.models
                        if (charsList.isEmpty()) {
                            Row(Modifier.padding(horizontal = 5.dp)) {
                                Text(
                                    text = "No characters found",
                                    color = Color.White,
                                    fontFamily = tahomaFont,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Fixed(2),
                                verticalItemSpacing = 5.dp,
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(charsList) { charModel ->
                                    Card(
                                        colors = CardDefaults
                                            .cardColors(
                                                containerColor = colorResource(R.color.lacosteGreen),
                                                contentColor = Color.White
                                            ),
                                        shape = RoundedCornerShape(35.dp),
                                        modifier = Modifier
                                            .width(180.dp)
                                            .wrapContentHeight(),
                                        onClick = { onNavigateToCharInfo(charModel.id) }
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(contentAlignment = Alignment.BottomEnd) {
                                                if (LocalInspectionMode.current) {
                                                    Image(
                                                        painter =
                                                            painterResource(R.drawable.rick_and_morty_prev),
                                                        contentDescription = "This is ${charModel.name}",
                                                        modifier = Modifier.height(180.dp),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                } else {

                                                    val context = LocalContext.current

                                                    val localImageFile = File(
                                                        context.filesDir,
                                                        "${charModel.id}.jpg"
                                                    )
                                                    AsyncImage(
                                                        model = ImageRequest
                                                            .Builder(context)
                                                            .data(if (localImageFile.exists())
                                                                localImageFile
                                                            else
                                                                charModel.image
                                                            ).crossfade(true)
                                                            .build(),
                                                        contentDescription = "This is ${charModel.name}",
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(1f),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                }
                                                Box(
                                                    Modifier
                                                        .size(40.dp, 20.dp)
                                                        .background(
                                                            color = colorResource(R.color.greenDark),
                                                            shape = RoundedCornerShape(topStart = 15.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Box(
                                                        Modifier.padding(end = 10.dp).size(10.dp).background(
                                                            shape = CircleShape,
                                                            color = when (charModel.status?.lowercase()) {
                                                                "alive" -> Color.Green
                                                                "dead" -> Color.Red
                                                                else -> Color.Gray
                                                            }
                                                        )
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                "${charModel.name}",
                                                fontFamily = causeFont,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Row(
                                                Modifier
                                                    .align(Alignment.CenterHorizontally)
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .weight(1f),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    Text(
                                                        "${charModel.species}",
                                                        fontFamily = causeFont,
                                                        textAlign = TextAlign.End,
                                                        fontSize = 15.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                Text(
                                                    "|",
                                                    modifier = Modifier.padding(horizontal = 3.dp)
                                                )
                                                Row(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .weight(1f)
                                                ) {
                                                    Text(
                                                        "${charModel.origin?.name}",
                                                        fontFamily = causeFont,
                                                        fontSize = 15.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(10.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                androidx.compose.material.pullrefresh.PullRefreshIndicator(
                    refreshing = isRefreshing,
                    state = pullRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter),
                    backgroundColor = colorResource(R.color.lacosteGreen),
                    contentColor = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    currentFilters: Map<String, String?> = mapOf(
        "Type 1" to "Value",
        "Type 2" to "Value",
        "Type 3" to "Value",
        "Type 4" to "Value",
        "Type 5" to "Value",
    ),
    onFilterSelected: (String, String?) -> Unit = { _, _ -> },
    onClearFilters: () -> Unit = {},
    onDismiss: () -> Unit = {},
    unfilteredUiState: UiState = UiState.Success(listOf(aChar, aChar, aChar, aChar, aChar, aChar)),
) {
    val sheetState = rememberModalBottomSheetState()
    val unfilteredCharsList = (unfilteredUiState as? UiState.Success)?.models ?: emptyList()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colorResource(R.color.lacosteGreen),
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filters", fontFamily = tahomaFont, color = Color.White)
                IconButton(onClick = onClearFilters) {
                    Icon(
                        painterResource(R.drawable.ic_clear),
                        contentDescription = "Clear",
                        tint = Color.White
                    )
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
            val filterOptions = listOf("Status", "Gender", "Species", "Origin", "Location")
            filterOptions.forEach { filterType ->
                FilterSection(
                    title = filterType,
                    selectedValue = currentFilters[filterType], //observe Map of filterType to state
                    options = when (filterType) {
                        "Status" -> unfilteredCharsList.mapNotNull { it.status }.distinct()
                        "Gender" -> unfilteredCharsList.mapNotNull { it.gender }.distinct()
                        "Species" -> unfilteredCharsList.mapNotNull { it.species }.distinct()
                        "Origin" -> unfilteredCharsList.mapNotNull { it.origin?.name }.distinct()
                        "Location" -> unfilteredCharsList.mapNotNull { it.location?.name }.distinct()
                        else -> emptyList()
                    },
                    onOptionSelected = { onFilterSelected(filterType, it) }
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun FilterSection(
    title: String,
    selectedValue: String?,
    options: List<String>,
    onOptionSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "$title: ${selectedValue ?: "All"}",
                color = Color.White,
                fontFamily = tahomaFont
            )
            Icon(
                painterResource(R.drawable.ic_menu),
                contentDescription = null,
                tint = Color.White
            )

        }
        if (expanded) {
            LazyColumn(modifier = Modifier.height(150.dp).padding(start = 16.dp)) {
                item {
                    Text(
                        "All",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOptionSelected(null); expanded = false }
                            .padding(vertical = 4.dp),
                        color = if (selectedValue == null) Color.Green else Color.White
                    )
                }
                items(options.size) { index ->
                    val option = options[index]
                    Text(
                        option,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOptionSelected(option); expanded = false }
                            .padding(vertical = 4.dp),
                        color = if (selectedValue == option) Color.Green else Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CharacterInfo(
    charId: Int?,
    charsViewModel: CharsViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by charsViewModel.unfilteredState.collectAsStateWithLifecycle()
    val charsList = (uiState as? UiState.Success)?.models ?: emptyList()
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
                        fontFamily = FontFamily(Font(R.font.get_schwifty))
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
fun CharactersListScreenPreview() {
    RickAndMortyTheme {
        CharactersListScreen()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CharacterInfoScreenPreview() {
    RickAndMortyTheme {
        CharacterInfoScreen()
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
fun FilterBottomSheetPreview() {
    RickAndMortyTheme {
        FilterBottomSheet()
    }
}
