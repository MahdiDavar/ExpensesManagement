package com.mahdidavar.expensesmanagement.core.design.components.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mahdidavar.expensesmanagement.R
import com.mahdidavar.expensesmanagement.core.design.theme.LocalAppColors
import com.mahdidavar.expensesmanagement.core.design.theme.yekan

@Composable
fun MyDeleteDialog(
    onDismiss: () -> Unit,
    onConfirmButton: () -> Unit,
    title: String = "حذف فاکتور",
    message: String = "آیا از حذف این فاکتور مطمئن هستید؟",
    warningMessage: String = "این عملیات قابل بازگشت نیست",
    confirmText: String = "حذف فاکتور"
) {
    val colors = LocalAppColors.current

    val cardShape = RoundedCornerShape(24.dp)

    Dialog(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.8f)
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
                    },
                    indication = null
                ) {}
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Delete icon
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(color = colors.warningBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    tint = colors.deleteAction,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))

            // Title
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = yekan,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(10.dp))

            // Warning message
            Text(
                text = message,
                fontSize = 13.sp,
                fontFamily = yekan,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = warningMessage,
                fontSize = 11.sp,
                fontFamily = yekan,
                color = colors.deleteAction,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            // Action buttons
            Button(
                onClick = onConfirmButton,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.deleteAction
                )
            ) {
                Text(
                    text = confirmText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan,
                    color = Color.White
                )
            }
            // Cancel
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.border
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colors.textPrimary
                )
            ) {
                Text(
                    text = "انصراف",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan
                )
            }
        }
    }
}


/*@Composable
fun MyDeleteDialog(
    onDismiss: () -> Unit,
    onConfirmButton: () -> Unit ,
    title : String = "حذف فاکتور" ,
    message : String = "آیا از حذف این فاکتور مطمئن هستید؟" ,
    warningMessage: String = "این عملیات قابل بازگشت نیست" ,
    confirmText : String= "حذف فاکتور"
) {
    val colors = LocalAppColors.current

    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.30f))
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null
            ) {
                onDismiss()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.8f)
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
                    },
                    indication = null
                ) {}
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Delete icon
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(color = colors.warningBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    tint = colors.deleteAction,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))

            // Title
            Text(
                text = title ,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = yekan,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(10.dp))

            // Warning message
            Text(
                text =message ,
                fontSize = 13.sp,
                fontFamily = yekan,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = warningMessage,
                fontSize = 11.sp,
                fontFamily = yekan,
                color = colors.deleteAction,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            // Action buttons
            Button(
                onClick = onConfirmButton,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.deleteAction
                )
            ) {
                Text(
                    text = confirmText ,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan,
                    color = Color.White
                )
            }
            // Cancel
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.border
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colors.textPrimary
                )
            ) {
                Text(
                    text = "انصراف",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = yekan
                )
            }
        }
    }
}*/