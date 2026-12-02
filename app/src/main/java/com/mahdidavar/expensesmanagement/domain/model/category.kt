package com.mahdidavar.expensesmanagement.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val id: Int,
    val name: String,
    val icon: ImageVector,
    val subset: List<String>,
    val gradientStartColor: Long = 0xFF4F6FE8L,
    val gradientEndColor: Long = 0xFF887AF4L
)

object CategoryList {
    val categoryItems = listOf(
        Category(
            id = 8,
            name = "قبض",
            icon = Icons.Default.Bolt,
            subset = listOf("اب", "برق", "تلفن", "موبایل"),
            gradientStartColor = 0xFFE7B600L,
            gradientEndColor = 0xFFFFD94DL
        ),

        Category(
            id = 7,
            name = "تفریح",
            icon = Icons.Default.Theaters,
            subset = listOf("کنسرت", "تئاتر", "سینما", "شهربازی", "گیم نت", "سایر"),
            gradientStartColor = 0xFFF52F77L,
            gradientEndColor = 0xFFFF719AL
        ),

        Category(
            id = 6,
            name = "اجاره",
            icon = Icons.Default.Home,
            subset = listOf("خانه", "مغازه", "شرکت"),
            gradientStartColor = 0xFF009D75L,
            gradientEndColor = 0xFF10CCA0L
        ),

        Category(
            id = 5,
            name = "حمل و نقل",
            icon = Icons.Default.DirectionsBus,
            subset = listOf("مترو", "تاکسی", "اتوبوس"),
            gradientStartColor = 0xFF6557F5L,
            gradientEndColor = 0xFF8D65F5L
        ),

        Category(
            id = 3,
            name = "خودرو",
            icon = Icons.Default.DirectionsCar,
            subset = listOf("بنزین", "تعمیرگاه", "جریمه", "بیمه"),
            gradientStartColor = 0xFF4F6FE8L,
            gradientEndColor = 0xFF887AF4L
        ),

        Category(
            id = 4,
            name = "خوراک",
            icon = Icons.Default.Restaurant,
            subset = listOf("رستوران", "کافی شاپ", "فست فود", "انلاین"),
            gradientStartColor = 0xFFFF9418L,
            gradientEndColor = 0xFFFFC857L
        ),

        Category(
            id = 2,
            name = "هزینه های ماهانه",
            icon = Icons.Default.CalendarMonth,
            subset = listOf(
                "باشگاه",
                "لباس",
                "دارو",
                "اینترنت",
                "کالا",
                "کتاب",
                "هدیه",
                "سایر",
            ),
            gradientStartColor = 0xFF873CE8L,
            gradientEndColor = 0xFFB55CF5L
        ),

        Category(
            id = 1,
            name = "خرید روزانه",
            icon = Icons.Default.ShoppingCart,
            subset = listOf(
                "اب معدنی",
                "نان",
                "سوپر مارکت",
                "سیگار",
                "مواد غذایی",
                "سایر",
            ),
            gradientStartColor = 0xFF168BFFL,
            gradientEndColor = 0xFF3F5BEEL
        ),
    )

    fun findByName(value: String): Category? {
        fun normalize(text: String): String {
            return text.trim()
                .replace('ي', 'ی')
                .replace('ك', 'ک')
                .replace("", "")
                .replace(" ", "")
        }

        val normalizedValue = normalize(value)

        return categoryItems.firstOrNull {
            normalize(it.name) == normalizedValue
        } ?: categoryItems.firstOrNull { category ->
            category.subset.any {
                normalize(it) == normalizedValue
            }
        }
    }
}