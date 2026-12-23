package com.example.rickandmorty.ui.screens.charactersList

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rickandmorty.R
import com.example.rickandmorty.ui.UIState
import com.example.rickandmorty.common.aChar
import com.example.rickandmorty.ui.theme.RickAndMortyTheme
import com.example.rickandmorty.ui.theme.tahomaFont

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
    unfilteredUIState: UIState = UIState.Success(listOf(aChar, aChar, aChar, aChar, aChar, aChar)),
) {
    val sheetState = rememberModalBottomSheetState()
    val unfilteredCharsList = (unfilteredUIState as? UIState.Success)?.models ?: emptyList()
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
                        fontFamily = tahomaFont,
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
                        fontFamily = tahomaFont,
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

@Preview(widthDp = 360, heightDp = 800)
@Composable
fun FilterBottomSheetPreview() {
    RickAndMortyTheme {
        FilterBottomSheet()
    }
}