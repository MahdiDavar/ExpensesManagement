package com.mahdidavar.expensesmanagement.ui.screens.showExpenses


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahdidavar.expensesmanagement.core.design.components.CategoryIcon
import com.mahdidavar.expensesmanagement.data.local.database.entity.InvoicesEntity
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.yekan
import com.mahdidavar.expensesmanagement.utills.byLocateAndSeparator

@Composable
fun MyDetailDialog(
    invoice: InvoicesEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalAppColors.current

    val cardShape = RoundedCornerShape(22.dp)
    val innerShape = RoundedCornerShape(15.dp)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(cardShape)
                .background(color = colors.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colors.border,
                    shape = cardShape
                )
                .clickable(
                    interactionSource = remember {
                        MutableInteractionSource()
                    } ,
                    indication = null
                ){}
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
            ) {
                Text(
                    text = "‹",
                    fontSize = 30.sp,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable { onDismiss() }
                        .padding(horizontal = 8.dp)
                )
                Text(
                    text = "جزئیات فاکتور",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan,
                    color = colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                Text(
                    text = "✎",
                    fontSize = 23.sp,
                    color = colors.textSecondary,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable { onEdit() }
                        .padding(horizontal = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Invoice information card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(color = colors.surface)
                    .border(
                        width = 1.dp,
                        color = colors.border,
                        shape = innerShape
                    )
                    .padding(12.dp)
            ) {
                // Price and category
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تومان",
                                fontSize = 13.sp,
                                fontFamily = yekan,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = invoice.price.toString().byLocateAndSeparator(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = yekan,
                                color = colors.primary
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    )
                    {
                        CategoryIcon(
                            categoryName = invoice.category,
                            size = 42.dp
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = invoice.category,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = yekan,
                            color = colors.textPrimary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(
                    color = colors.border,
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(8.dp))
                // Category
                InvoiceDetailRow(
                    title = "دسته بندی",
                    value = invoice.category,
                    textColor = colors.textPrimary
                )

                // Subcategory
                InvoiceDetailRow(
                    title = "زیر دسته بندی",
                    value = invoice.subCategory,
                    textColor = colors.textPrimary
                )

                // Description
                InvoiceDetailRow(
                    title = "توضیحات",
                    value = invoice.des ?: "",
                    textColor = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Date
                InvoiceDateTimeBox(
                    title = "تاریخ",
                    value = invoice.persianDate,
                    icon = Icons.Default.CalendarMonth
                )
                Spacer(Modifier.height(14.dp))
                // Time
                InvoiceDateTimeBox(
                    title = "زمان",
                    value = invoice.time,
                    icon = Icons.Default.Timer
                )

                Spacer(Modifier.height(14.dp))
                // Edit button
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryDark
                    )
                )
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "ویرایش فاکتور",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = yekan,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "✎",
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Delete button
                Button(
                    onClick = onDelete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.border
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.deleteAction
                    )
                )
                {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "حذف فاکتور",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = yekan,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }

}


@Composable
private fun InvoiceDetailRow(
    title: String,
    value: String,
    textColor: Color
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = yekan,
                color = textColor
            )
            Text(
                text = value.ifBlank { "—" },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = yekan,
                color = textColor,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun InvoiceDateTimeBox(
    title: String,
    value: String,
    icon: ImageVector
) {
    val colors = LocalAppColors.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colors.border,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row (
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp),
                horizontalArrangement = Arrangement.End ,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.width(25.dp))
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontFamily = yekan,
                    color = colors.textSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.surface)
                    .border(
                        1.dp,
                        colors.border,
                        RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
