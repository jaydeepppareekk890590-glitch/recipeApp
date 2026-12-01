package com.example.recipeapp

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface CategorySource {
    suspend fun cached(): List<Category>?
    suspend fun fetch(): List<Category>
}

class RecipeCache(context: Context, name: String = "categories.json") {
    private val file = AtomicFile(File(context.filesDir, name))

    fun read(): List<Category>? {
        if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) return null
        val raw = file.openRead().use { require(it.channel.size() <= 2_000_000); it.readBytes().toString(Charsets.UTF_8) }
        val document = JSONObject(raw)
        require(document.getInt("version") == 1)
        val list = document.getJSONArray("categories")
        require(list.length() <= 100)
        val categories = (0 until list.length()).map { index ->
            val entry = list.getJSONObject(index)
            requireNotNull(CategoryRules.category(CategoryDto(entry.getString("id"), entry.getString("name"), entry.getString("image"), entry.getString("description"))))
        }
        require(categories.map { it.idCategory }.distinct().size == categories.size)
        return categories
    }

    fun write(categories: List<Category>) {
        require(categories.size <= 100 && categories.map { it.idCategory }.distinct().size == categories.size)
        require(categories.all { CategoryRules.category(CategoryDto(it.idCategory, it.strCategory, it.strCategoryThumb, it.strCategoryDescription)) == it })
        val entries = JSONArray()
        categories.forEach { entries.put(JSONObject().put("id", it.idCategory).put("name", it.strCategory).put("image", it.strCategoryThumb).put("description", it.strCategoryDescription)) }
        val bytes = JSONObject().put("version", 1).put("categories", entries).toString().toByteArray()
        require(bytes.size <= 2_000_000)
        val stream = file.startWrite()
        try { stream.write(bytes); file.finishWrite(stream) } catch (e: Exception) { file.failWrite(stream); throw e }
    }
}

class RecipeRepository(context: Context, private val api: ApiService = recipeService) : CategorySource {
    private val cache = RecipeCache(context.applicationContext)
    override suspend fun cached() = withContext(Dispatchers.IO) { cache.read() }
    override suspend fun fetch(): List<Category> {
        val categories = CategoryRules.categories(api.getCategories())
        withContext(Dispatchers.IO) { try { cache.write(categories) } catch (e: CancellationException) { throw e } catch (_: Exception) { } }
        return categories
    }
}
