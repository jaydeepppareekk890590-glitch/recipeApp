package com.example.recipeapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetails(category: Category?, loading: Boolean, failed: Boolean, back: () -> Unit, retry: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(category?.strCategory ?: stringResource(R.string.category)) }, navigationIcon = {
            IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back)) }
        })
    }) { padding ->
        if (category == null) Box(Modifier.fillMaxSize().padding(padding)) {
            RecipeMessage(if (loading) R.string.loading else if (failed) R.string.load_error else R.string.unavailable,
                loading = loading, retry = if (loading) null else retry)
        } else Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp).testTag("category_detail")) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceVariant) {
                CategoryImage(category, Modifier.fillMaxWidth().height(230.dp).padding(16.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(category.strCategory, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Text(category.strCategoryDescription.ifBlank { stringResource(R.string.no_description) }, style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag("description"))
        }
    }
}

@Composable
fun CategoryImage(category: Category, modifier: Modifier = Modifier) {
    SubcomposeAsyncImage(model = category.strCategoryThumb.ifBlank { null }, contentDescription = category.strCategory,
        contentScale = ContentScale.Fit, modifier = modifier,
        loading = { Box(Modifier.testTag("image_loading_${category.idCategory}"), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) } },
        success = { SubcomposeAsyncImageContent(modifier = Modifier.testTag("image_ready_${category.idCategory}")) },
        error = { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(painterResource(R.drawable.recipe_icon), null, tint = Color.Unspecified, modifier = Modifier.size(42.dp))
            Text(stringResource(R.string.image_unavailable), style = MaterialTheme.typography.labelSmall)
        } })
}
