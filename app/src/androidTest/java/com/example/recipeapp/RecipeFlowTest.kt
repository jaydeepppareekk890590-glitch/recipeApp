package com.example.recipeapp

import android.app.Application
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.ViewModelStore
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.recipeapp.ui.theme.RecipeAppTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class RecipeFlowTest {
    @get:Rule val compose = createComposeRule()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentation.targetContext.applicationContext as Application
    private val store = ViewModelStore()
    private val dark = mutableStateOf(false)
    private lateinit var restoration: StateRestorationTester
    private lateinit var nav: NavHostController
    private val sample = listOf(
        Category("1", "Beef", "https://www.themealdb.com/images/category/beef.png", "Explore the beef category and its food traditions."),
        Category("2", "Chicken", "https://www.themealdb.com/images/category/chicken.png", "Explore the chicken category and discover how it is used in different dishes."),
        Category("3", "Dessert", "https://www.themealdb.com/images/category/dessert.png", "Discover sweet dishes in the dessert category.")
    )
    private class Source(private val data: List<Category>, private val saved: List<Category>? = null) : CategorySource {
        @Volatile var failed = false
        var gate: CompletableDeferred<Unit>? = null
        override suspend fun cached() = saved
        override suspend fun fetch(): List<Category> { gate?.await(); delay(300); if (failed) throw IOException("Test connection failure"); return data }
    }

    @After fun close() { store.clear() }

    private fun launch(source: CategorySource): MainViewModel {
        val model = MainViewModel(app, source)
        store.put("recipe", model)
        restoration = StateRestorationTester(compose)
        restoration.setContent {
            RecipeAppTheme(darkTheme = dark.value) {
                nav = rememberNavController()
                RecipeApp(nav, model)
            }
        }
        return model
    }
    private fun awaitGrid() = compose.waitUntil(10_000) { compose.onAllNodesWithTag("category_grid").fetchSemanticsNodes().isNotEmpty() }
    private fun hideKeyboard() { closeSoftKeyboard(); compose.waitForIdle(); SystemClock.sleep(200) }

    @Test fun retrySearchDetailsRestorationAndOfflineBrowsing() {
        val source = Source(sample).apply { failed = true }
        val model = launch(source)
        compose.waitUntil(10_000) { !model.state.value.loading }
        compose.onNodeWithText(app.getString(R.string.load_error)).assertExists()
        capture("network-error")
        source.failed = false
        compose.onNodeWithTag("retry").performClick()
        awaitGrid()
        compose.waitUntil(25_000) {
            sample.all { category -> compose.onAllNodesWithTag("image_ready_${category.idCategory}", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        }
        capture("categories")
        compose.onNodeWithTag("search").performTextReplacement("CHICKEN")
        hideKeyboard()
        compose.onNodeWithTag("category_1").assertIsNotDisplayed()
        capture("search")
        compose.onNodeWithTag("category_2").performClick()
        compose.onNodeWithTag("category_detail").assertExists()
        compose.onNodeWithTag("description").assertTextEquals(sample[1].strCategoryDescription)
        capture("category-detail")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("category_detail").assertExists()
        compose.onNodeWithTag("description").assertTextEquals(sample[1].strCategoryDescription)
        compose.onNodeWithContentDescription(app.getString(R.string.back)).performClick()
        awaitGrid()
        compose.onNodeWithTag("search").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("CHICKEN")))
        compose.onNodeWithTag("search").performTextReplacement("missing food")
        hideKeyboard()
        compose.onNodeWithText(app.getString(R.string.no_results)).assertExists()
        capture("no-results")
        compose.onNodeWithTag("search").performTextClearance()
        hideKeyboard()
        source.failed = true
        compose.onNodeWithTag("refresh").performClick()
        compose.waitUntil(10_000) { model.state.value.failed && !model.state.value.loading }
        compose.onNodeWithTag("offline_notice").assertExists()
        capture("offline-copy")
        compose.runOnIdle { dark.value = true }
        capture("dark-mode")
        source.failed = false
        compose.onNodeWithTag("refresh").performClick()
        compose.waitUntil(10_000) { !model.state.value.loading && !model.state.value.failed }
        compose.runOnIdle { nav.navigate("category/999") }
        compose.onNodeWithText(app.getString(R.string.unavailable)).assertExists()
        capture("unavailable")
    }

    @Test fun emptyResponseHasExplicitState() {
        val gate = CompletableDeferred<Unit>()
        val source = Source(emptyList()).apply { this.gate = gate }
        val model = launch(source)
        compose.onNodeWithText(app.getString(R.string.loading)).assertExists()
        capture("loading")
        gate.complete(Unit)
        compose.waitUntil(10_000) { !model.state.value.loading }
        compose.onNodeWithText(app.getString(R.string.empty_categories)).assertExists()
        capture("empty-categories")

    }

    @Test fun cachedCategoryWorksWhenNetworkFailsAndBlankImageHasFallback() {
        val data = listOf(sample[0].copy(strCategoryThumb = "", strCategoryDescription = ""))
        val source = Source(data, data).apply { failed = true }
        val model = launch(source)
        awaitGrid()
        compose.waitUntil(10_000) { model.state.value.failed && !model.state.value.loading }
        compose.onNodeWithText(app.getString(R.string.image_unavailable)).assertExists()
        capture("image-fallback")
        compose.onNodeWithTag("category_1").performClick()
        compose.onNodeWithText(app.getString(R.string.no_description)).assertExists()
        assertTrue(model.state.value.savedCopy)
    }

    private fun capture(name: String) {
        hideKeyboard()
        SystemClock.sleep(300)
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        assertNotNull(bitmap)
        val directory = File(app.filesDir, "screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
