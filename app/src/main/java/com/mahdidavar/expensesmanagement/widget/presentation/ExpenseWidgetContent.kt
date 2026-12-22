package com.mahdidavar.expensesmanagement.widget.presentation

import android.annotation.SuppressLint
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter
import com.mahdidavar.expensesmanagement.core.common.format.NumberFormatter.formatPrice
import com.mahdidavar.expensesmanagement.feature.budget.domain.model.BudgetWarningType
import com.mahdidavar.expensesmanagement.widget.action.OpenWidgetAction
import com.mahdidavar.expensesmanagement.widget.createBudgetProgressBitmap
import com.mahdidavar.expensesmanagement.widget.domain.ExpenseWidgetState
import androidx.compose.ui.graphics.Color as ComposeColor


@SuppressLint("RestrictedApi")
@Composable
fun ExpenseWidgetContent(
    state: ExpenseWidgetState
) {
    val progressBitmapColor = when (state.warningType) {
        BudgetWarningType.NORMAL -> Color.rgb(0, 225, 175)
        BudgetWarningType.WARNING -> Color.rgb(255, 190, 75)
        BudgetWarningType.DANGER -> Color.rgb(255, 85, 95)
    }

    val white = Color.WHITE
    val darkBlue = Color.rgb(17, 34, 75)
    val green = Color.rgb(0, 220, 165)
    val purple = Color.rgb(169, 80, 245)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .clickable(actionRunCallback<OpenWidgetAction>())
    ) {
        // تصویر پس‌زمینه
        Image(
            provider = ImageProvider(R.drawable.widget_background),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // لایه تاریک روی تصویر
        Image(
            provider = ImageProvider(R.drawable.widget_gradient_overlay),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {

            // سربرگ
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth(),
                //   .height(76.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // تاریخ
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(24.dp)
                        .background(ColorProvider(ComposeColor(white)))
                        .padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = NumberFormatter.formatPersianDigits(state.currentDate),
                            style = TextStyle(
                                color = ColorProvider(ComposeColor(darkBlue)),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = state.weekDay,
                            style = TextStyle(
                                color = ColorProvider(ComposeColor(darkBlue)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(GlanceModifier.defaultWeight())

                // خوشامدگویی
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "سلام ${state.username}",
                        style = TextStyle(
                            color = ColorProvider(ComposeColor(white)),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(GlanceModifier.height(3.dp))

                    Text(
                        text = "مدیریت هزینه‌های شما",
                        style = TextStyle(
                            color = ColorProvider(ComposeColor(white)),
                            fontSize = 15.sp
                        )
                    )
                }

                Spacer(GlanceModifier.width(12.dp))

                // لوگوی برنامه
                Image(
                    provider = ImageProvider(R.drawable.expenses_logo),
                    contentDescription = null,
                    modifier = GlanceModifier
                        .size(52.dp)
                        .cornerRadius(22.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(GlanceModifier.height(10.dp))

            // محتوای اصلی
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // نمودار سمت چپ
                Box(
                    modifier = GlanceModifier
                        .width(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(
                            createBudgetProgressBitmap(
                                progress = state.progress,
                                progressColor = progressBitmapColor
                            )
                        ),
                        contentDescription = "درصد مصرف بودجه",
                        modifier = GlanceModifier.size(120.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${(state.progress.coerceIn(0f, 1f) * 100).toInt()}%",
                            style = TextStyle(
                                color = ColorProvider(ComposeColor(Color.WHITE)),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        )

                        Spacer(GlanceModifier.height(5.dp))

                        Text(
                            text = "بودجه ماهانه",
                            style = TextStyle(
                                color = ColorProvider(ComposeColor(Color.WHITE)),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }

                // خط عمودی وسط ویجت
                Box(
                    modifier = GlanceModifier
                        .width(1.dp)
                        .height(150.dp)
                        .background(ColorProvider(ComposeColor(white)))
                ) {}


                // اطلاعات مالی سمت راست
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // مجموع هزینه‌ها
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(38.dp)
                                .cornerRadius(50.dp)
                                .background(ColorProvider(ComposeColor(green))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↓",
                                style = TextStyle(
                                    color = ColorProvider(ComposeColor(white)),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(GlanceModifier.width(12.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تومان",
                                    style = TextStyle(
                                        color = ColorProvider(ComposeColor(white)),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(GlanceModifier.width(5.dp))
                                Text(
                                    text = formatPrice(state.spentAmount),
                                    style = TextStyle(
                                        color = ColorProvider(ComposeColor(white)),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(GlanceModifier.height(4.dp))

                            Text(
                                text = "مجموع هزینه‌ها",
                                style = TextStyle(
                                    color = ColorProvider(ComposeColor(white)),
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }

                    // خط جداکننده
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                ColorProvider(
                                    ComposeColor(
                                        Color.argb(
                                            100, 255, 255, 255
                                        )
                                    )
                                )
                            )
                    ) {}

                    // بودجه
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(38.dp)
                                .cornerRadius(50.dp)
                                .background(ColorProvider(ComposeColor(purple))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↑",
                                style = TextStyle(
                                    color = ColorProvider(ComposeColor(white)),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(GlanceModifier.width(10.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تومان",
                                    style = TextStyle(
                                        color = ColorProvider(ComposeColor(white)),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(GlanceModifier.width(5.dp))
                                Text(
                                    text = formatPrice(state.totalBudget),
                                    style = TextStyle(
                                        color = ColorProvider(ComposeColor(white)),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Spacer(GlanceModifier.height(4.dp))

                            Text(
                                text = "بودجه ماهانه",
                                style = TextStyle(
                                    color = ColorProvider(ComposeColor(white)),
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }

                    // دکمه مشاهده جزئیات
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(18.dp)
                                .background(ColorProvider(ComposeColor(darkBlue)))
                                .clickable(
                                    actionRunCallback<OpenWidgetAction>()
                                )
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 10.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مشاهده جزئیات  ❯",
                                style = TextStyle(
                                    color = ColorProvider(ComposeColor(white)),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                }
            }

        }
    }
}
