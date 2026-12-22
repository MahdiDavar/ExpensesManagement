package com.mahdidavar.expensesmanagement.feature.budget.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastJoinToString
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.tokens.AppShapes
import com.mahdidavar.expensesmanagement.core.design.tokens.AppSpacing
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter

@Composable
fun BudgetBottomSheetContent(
    currentBudget: Long?,
    onSave: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    var budget by rememberSaveable(currentBudget) {
        mutableStateOf(currentBudget?.toString() ?: "")
    }

    val budgetAmount = budget.toLongOrNull()

    val hasBudgetError = budget.isNotBlank() && (budgetAmount == null || budgetAmount < 0L)

    val keyboardController = LocalSoftwareKeyboardController.current

    fun saveCurrentBudget() {
        val amount = budgetAmount ?: return

        if (amount <= 0) return

        keyboardController?.hide()
        onSave(amount)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AppSpacing.LG)
    ) {
        // عنوان فرم
        Row(
            modifier = Modifier.Companion.fillMaxWidth(),
            verticalAlignment = Alignment.Companion.CenterVertically,
            horizontalArrangement = Arrangement.Center
        )
        {
            Column(
                modifier = Modifier.Companion.weight(1f),
                horizontalAlignment = Alignment.Companion.End
            ) {
                Text(
                    text = if (currentBudget == null) "ثبت بودجه" else "ویرایش بودجه",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Companion.Bold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.Companion.height(AppSpacing.XS))
                Text(
                    text = "میزان بودجه ماهانه خود را مشخص کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Spacer(Modifier.Companion.width(AppSpacing.MD))
            Box(
                modifier = Modifier.Companion
                    .size(48.dp)
                    .background(
                        color = colors.primary.copy(alpha = 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Companion.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = colors.primaryDark,
                    modifier = Modifier.Companion.size(25.dp)
                )
            }
        }
        Spacer(Modifier.Companion.height(AppSpacing.XL))

        // فیلد ورود مبلغ
        OutlinedTextField(
            modifier = Modifier.Companion.fillMaxWidth(),
            value = budget,
            onValueChange = { input ->
                budget = input.mapNotNull { char ->
                    when (char) {
                        in '0'..'9' -> char

                        in '۰'..'۹' -> {
                            ('0'.code + (char - '۰')).toChar()
                        }

                        in '٠'..'٩' -> {
                            ('0'.code + (char - '٠')).toChar()
                        }

                        else -> null
                    }
                }.fastJoinToString("")
            },
            visualTransformation = BudgetAmountVisualTransformation(),
            label = {
                Text("مبلغ بودجه")
            },
            isError = hasBudgetError,
            placeholder = {
                Text("مثلاً ۵۰۰۰۰۰۰")
            },
            trailingIcon = {
                Text(
                    text = "تومان",
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Companion.Medium,
                    modifier = Modifier.Companion.padding(end = AppSpacing.SM)
                )
            },
            supportingText = {
                when {
                    budget.isBlank() ->
                        Text(text = "مبلغ را به تومان وارد کنید")

                    budgetAmount == null ->
                        Text(
                            text = "مبلغ واردشده بیش از محدوده مجاز است",
                            color = colors.error
                        )

                    budgetAmount <= 0 ->
                        Text(
                            text = "مبلغ بودجه باید بیشتر از صفر باشد",
                            color = colors.error
                        )

                    else ->
                        Text(text = "مبلغ معتبر است")
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Companion.Number
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    saveCurrentBudget()
                }
            )
        )

        AnimatedVisibility(
            visible = budgetAmount != null && budgetAmount > 0L,
            enter = fadeIn(
                animationSpec = tween(300)
            ) + expandVertically(
                animationSpec = tween(300)
            ) + slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { it / 4 }
            ),
            exit = fadeOut(
                animationSpec = tween(200)
            ) + shrinkVertically(
                animationSpec = tween(200)
            )
        )
        {
            Surface(
                modifier = Modifier.Companion
                    .fillMaxWidth()
                    .padding(top = AppSpacing.MD),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                color = colors.primary.copy(alpha = 0.08f)
            ) {
                Column(
                    modifier = Modifier.Companion.padding(AppSpacing.MD),
                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {
                    Text(
                        text = "پیش ‌نمایش مبلغ بودجه",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.Companion.height(AppSpacing.SM))
                    Row(
                        modifier = Modifier.Companion.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Companion.CenterVertically
                    ) {
                        Text(
                            text = "تومان",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.Companion.width(AppSpacing.SM))
                        AnimatedContent(
                            targetState = budgetAmount ?: 0L,
                            transitionSpec = {
                                (
                                        fadeIn(tween(250)) +
                                                slideInVertically(
                                                    tween(250),
                                                    initialOffsetY = { it / 4 }
                                                )
                                        ) togetherWith (
                                        fadeOut(tween(200)) +
                                                slideOutVertically(
                                                    tween(200),
                                                    targetOffsetY = { -it / 4 }
                                                )
                                        )
                            },
                            label = "BudgetPreviewAnimation"
                        ) { amount ->
                            Text(
                                text = NumberFormatter.formatPrice(amount),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Companion.ExtraBold,
                                color = colors.primaryDark,
                                maxLines = 1,
                                overflow = TextOverflow.Companion.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.Companion.height(AppSpacing.XL))

        // دکمه ذخیره
        Button(
            modifier = Modifier.Companion
                .fillMaxWidth()
                .height(54.dp),
            enabled = budgetAmount != null && budgetAmount > 0L,
            shape = AppShapes.Large,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primaryDark,
                contentColor = colors.onPrimary
            ),
            onClick = {
                saveCurrentBudget()
            }
        ) {
            Text(
                text = if (currentBudget == null) "ثبت بودجه" else "ذخیره تغییرات",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Companion.Bold
            )
        }
    }
}


private class BudgetAmountVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        // افزودن جداکننده هزارگان
        val formattedText = originalText
            .reversed()
            .chunked(3)
            .joinToString(",")
            .reversed()

        val offSetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(
                    0,
                    originalText.length
                )
                val separators = (1..safeOffset).count { index ->
                    (originalText.length - index) % 3 == 0 &&
                            index < originalText.length
                }
                return safeOffset + separators
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(
                    0,
                    formattedText.length
                )
                return formattedText
                    .take(safeOffset)
                    .count(Char::isDigit)
                    .coerceIn(0, originalText.length)
            }
        }
        return TransformedText(
            text = androidx.compose.ui.text.AnnotatedString(formattedText),
            offsetMapping = offSetMapping
        )
    }

}