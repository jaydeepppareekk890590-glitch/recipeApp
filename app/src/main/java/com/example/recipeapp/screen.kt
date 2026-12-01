package com.example.recipeapp

sealed class screen(val route :String) {
    object recipeScreen:screen("recipeScreen")
    object DetailScreen:screen("category/{id}")
}
