package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.KebabDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.ui.graphics.vector.ImageVector

fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
    "coffee" -> Icons.Rounded.Coffee
    "rice" -> Icons.Rounded.RiceBowl
    "fried" -> Icons.Rounded.LocalFireDepartment
    "skewer" -> Icons.Rounded.KebabDining
    "snack" -> Icons.Rounded.Cookie
    "food" -> Icons.Rounded.Fastfood
    else -> Icons.Rounded.Restaurant
}

val categoryIconOptions: List<Pair<String, String>> = listOf(
    "coffee" to "Minuman",
    "rice" to "Nasi",
    "fried" to "Gorengan",
    "skewer" to "Sate",
    "snack" to "Snack",
    "food" to "Makanan",
)
