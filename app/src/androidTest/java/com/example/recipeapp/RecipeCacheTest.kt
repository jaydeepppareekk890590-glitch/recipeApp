package com.example.recipeapp

import android.app.Application
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RecipeCacheTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    @Test fun cachedCategoriesSurviveReopen() {
        val name = "cache-test-${UUID.randomUUID()}.json"
        val file = File(context.filesDir, name)
        try {
            val cache = RecipeCache(context, name)
            assertNull(cache.read())
            val data = listOf(Category("1", "Beef", "https://www.themealdb.com/images/category/beef.png", "Notes"))
            cache.write(data)
            assertEquals(data, RecipeCache(context, name).read())
            cache.write(emptyList())
            assertTrue(RecipeCache(context, name).read()!!.isEmpty())
        } finally { file.delete() }
    }

    @Test fun corruptCacheFailsWithoutBeingErased() {
        val name = "cache-test-${UUID.randomUUID()}.json"
        val file = File(context.filesDir, name).apply { writeText("{bad") }
        try {
            try { RecipeCache(context, name).read(); fail("Corrupt cache should fail") } catch (_: Exception) { }
            assertEquals("{bad", file.readText())
        } finally { file.delete() }
    }

    @Test fun newerRequestCancelsOldResult() {
        var calls = 0
        var cancelled = false
        val source = object : CategorySource {
            override suspend fun cached(): List<Category>? = null
            override suspend fun fetch(): List<Category> {
                calls++
                if (calls == 1) try { delay(2000) } catch (e: CancellationException) { cancelled = true; throw e }
                return listOf(Category("2", "Chicken", "", ""))
            }
        }
        val store = ViewModelStore()
        lateinit var model: MainViewModel
        try {
            instrumentation.runOnMainSync { model = MainViewModel(context.applicationContext as Application, source); store.put("test", model) }
            val started = android.os.SystemClock.uptimeMillis() + 5000
            while (calls == 0 && android.os.SystemClock.uptimeMillis() < started) android.os.SystemClock.sleep(20)
            instrumentation.runOnMainSync { model.reload() }
            val end = android.os.SystemClock.uptimeMillis() + 5000
            while (model.state.value.loading && android.os.SystemClock.uptimeMillis() < end) android.os.SystemClock.sleep(20)
            assertTrue(cancelled)
            assertEquals("Chicken", model.state.value.list.single().strCategory)
            assertFalse(model.state.value.failed)
        } finally { instrumentation.runOnMainSync { store.clear() } }
    }
}
