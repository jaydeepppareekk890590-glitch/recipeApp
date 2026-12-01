package com.example.recipeapp

import java.net.URI

data class Category(val idCategory: String, val strCategory: String, val strCategoryThumb: String, val strCategoryDescription: String)
data class CategoryDto(val idCategory: String? = null, val strCategory: String? = null, val strCategoryThumb: String? = null, val strCategoryDescription: String? = null)
data class CategoriesResponse(val categories: List<CategoryDto?>? = null)

object CategoryRules {
    fun imageUrl(value: String?): String {
        if (value.isNullOrBlank()) return ""
        return try {
            val uri = URI(value.trim())
            if (uri.scheme == "https" && uri.host in listOf("www.themealdb.com", "themealdb.com") && uri.userInfo == null && uri.port in listOf(-1, 443) && uri.path.startsWith("/images/")) uri.toString() else ""
        } catch (_: Exception) { "" }
    }

    fun category(value: CategoryDto): Category? {
        val id = value.idCategory?.trim().orEmpty()
        val name = value.strCategory?.trim().orEmpty()
        val description = value.strCategoryDescription?.trim().orEmpty()
        if (!id.matches(Regex("[0-9]{1,12}")) || name.length !in 1..80 || description.length > 20000) return null
        return Category(id, name, imageUrl(value.strCategoryThumb), description)
    }

    fun categories(response: CategoriesResponse): List<Category> {
        val raw = requireNotNull(response.categories)
        require(raw.size <= 100)
        val result = raw.filterNotNull().mapNotNull(::category).distinctBy { it.idCategory }
        require(raw.isEmpty() || result.isNotEmpty())
        return result
    }
}
