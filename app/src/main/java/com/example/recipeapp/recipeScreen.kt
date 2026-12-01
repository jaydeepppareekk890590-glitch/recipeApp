package com.example.recipeapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(state: RecipeState, retry: () -> Unit, navigateToDetail: (Category) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = state.list.filter { it.strCategory.contains(query.trim(), ignoreCase = true) }
    Scaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = retry, enabled = !state.loading, modifier = Modifier.testTag("refresh")) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                }
            }
            if (state.loading && state.list.isEmpty()) RecipeMessage(R.string.loading, loading = true)
            else if (state.list.isEmpty() && state.failed) RecipeMessage(R.string.load_error, retry = retry)
            else if (state.list.isEmpty()) RecipeMessage(R.string.empty_categories, retry = retry)
            else {
                if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 12.dp))
                if (state.failed) Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.saved_copy), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f).testTag("offline_notice"))
                    TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
                }
                OutlinedTextField(value = query, onValueChange = { if (it.length <= 80) query = it }, label = { Text(stringResource(R.string.search)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true, shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).testTag("search"))
                if (filtered.isEmpty()) RecipeMessage(R.string.no_results)
                else LazyVerticalGrid(columns = GridCells.Adaptive(150.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.testTag("category_grid")) {
                    items(filtered, key = { it.idCategory }) { category -> CategoryItem(category) { navigateToDetail(category) } }
                }
            }
        }
    }
}

@Composable
fun RecipeMessage(message: Int, loading: Boolean = false, retry: (() -> Unit)? = null) {
    Box(Modifier.fillMaxSize().padding(24.dp).testTag("message"), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (loading) { CircularProgressIndicator(); Spacer(Modifier.height(16.dp)) }
            Text(stringResource(message), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (retry != null) TextButton(onClick = retry, modifier = Modifier.testTag("retry")) { Text(stringResource(R.string.retry)) }
        }
    }
}

@Composable
fun CategoryItem(category: Category, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag("category_${category.idCategory}")) {
        CategoryImage(category, Modifier.fillMaxWidth().height(130.dp).padding(12.dp))
        Text(category.strCategory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 18.dp))
    }
}
