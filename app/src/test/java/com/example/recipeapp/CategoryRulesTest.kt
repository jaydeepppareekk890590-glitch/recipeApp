package com.example.recipeapp

import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class CategoryRulesTest {
    private fun dto(id: String? = "1", name: String? = "Beef", image: String? = "https://www.themealdb.com/images/category/beef.png", description: String? = "Category notes") = CategoryDto(id, name, image, description)

    @Test fun normalizesOptionalFieldsAndRejectsInvalidRecords() {
        val value = CategoryRules.category(dto(name = "  Beef  ", description = null))!!
        assertEquals("Beef", value.strCategory)
        assertEquals("", value.strCategoryDescription)
        listOf(dto(id = null), dto(id = "../1"), dto(name = " "), dto(name = "A".repeat(81)), dto(description = "A".repeat(20001))).forEach { assertNull(CategoryRules.category(it)) }
    }

    @Test fun acceptsOnlyExpectedHttpsImageHostAndPath() {
        val valid = "https://www.themealdb.com/images/category/chicken.png"
        assertEquals(valid, CategoryRules.imageUrl(valid))
        listOf(null, "", "http://www.themealdb.com/images/category/chicken.png", "https://example.com/images/a.png", "https://www.themealdb.com.evil.example/images/a.png",
            "file:///private/image.png", "https://user@www.themealdb.com/images/a.png", "https://www.themealdb.com:8080/images/a.png", "https://www.themealdb.com/api.php", "bad uri").forEach { assertEquals("", CategoryRules.imageUrl(it)) }
    }

    @Test fun responseDeduplicatesAndSupportsGenuineEmptyResults() {
        val result = CategoryRules.categories(CategoriesResponse(listOf(dto(), null, dto(id = "bad"), dto(), dto(id = "2", name = "Chicken"))))
        assertEquals(listOf("1", "2"), result.map { it.idCategory })
        assertTrue(CategoryRules.categories(CategoriesResponse(emptyList())).isEmpty())
        listOf(CategoriesResponse(null), CategoriesResponse(listOf(null)), CategoriesResponse(List(101) { dto() })).forEach {
            try { CategoryRules.categories(it); fail("Invalid response should fail") } catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun gsonNullsCannotEscapeIntoUiRecords() {
        val response = Gson().fromJson("""{"categories":[{"idCategory":"1","strCategory":"Beef","strCategoryThumb":null,"strCategoryDescription":null},null,{"idCategory":null}]}""", CategoriesResponse::class.java)
        val result = CategoryRules.categories(response)
        assertEquals(1, result.size)
        assertEquals("", result.single().strCategoryThumb)
        assertEquals("", result.single().strCategoryDescription)
    }
}
