package com.mahdidavar.expensesmanagement.feature.statistics.presentation.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CarRepair
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ExpensesCategory(
    val title: String,
    val color: Color,
    val icon: ImageVector
) {
    DAILY_SHOPPING(
        "خرید روزانه",
        Color(0xFF168BFFL),
        Icons.Rounded.ShoppingBag
    ),
    MONTHLY_SHOPPING(
        "هزینه های ماهانه",
        Color(0xFF873CE8L),
        Icons.Rounded.ShoppingCart
    ),
    CAR(
        "خودرو",
        Color(0xFF4F6FE8L),
        Icons.Rounded.CarRepair
    ),
    FOOD(
        "خوراک",
        Color(0xFFFF9418L),
        Icons.Rounded.Restaurant
    ),

    TRANSPORT(
        "حمل و نقل",
        Color(0xFF6557F5L),
        Icons.Rounded.DirectionsBus
    ),

    HOME(
        "اجاره",
        Color(0xFF009D75L),
        Icons.Rounded.Home
    ),
    ENTERTAINMENT(
        "تفریح",
        Color(0xFFF52F77L),
        Icons.Rounded.Movie
    ),
    Bill(
        "قبض",
        Color(0xFFE7B600L),
        Icons.Rounded.Paid
    ),

    HEALTH(
        "سلامت",
        Color(0xFFF44336),
        Icons.Rounded.LocalHospital
    ),

    EDUCATION(
        "آموزش",
        Color(0xFF3F51B5),
        Icons.Rounded.School
    ),

    OTHER(
        "سایر",
        Color.Gray,
        Icons.Rounded.Category
    );

    companion object {
        fun fromTitle(title: String): ExpensesCategory {
            return entries.firstOrNull {
                it.title == title
            } ?: OTHER
        }
    }
}