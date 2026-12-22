package com.mahdidavar.expensesmanagement.feature.invoice.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.mahdidavar.expensesmanagement.navigation.BottomNavigation
import com.mahdidavar.expensesmanagement.core.design.components.dialog.MyDeleteDialog
import com.mahdidavar.expensesmanagement.feature.invoice.presentation.viewModel.ShowInvoicesViewModel


@Composable
fun ShowInvoiceScreen(
    navController: NavHostController,
    widgetInvoiceId: Int = 0,
    viewModel: ShowInvoicesViewModel = hiltViewModel(),
    onProfileClick: () -> Unit = {},
    onEditInvoiceClick: (Int) -> Unit = {}
) {
    val invoiceListState by viewModel.invoiceListUiState.collectAsStateWithLifecycle()
    var widgetInvoiceHandled by remember(widgetInvoiceId) {
        mutableStateOf(false)
    }

    LaunchedEffect(widgetInvoiceId, invoiceListState.invoices) {
        if (
            widgetInvoiceId > 0 &&
            invoiceListState.invoices.isNotEmpty() &&
            !widgetInvoiceHandled
        ) {
            viewModel.openInvoiceFromWidget(widgetInvoiceId)
            widgetInvoiceHandled = true
        }
    }

    Box {
        ShowInvoicesContent(
            state = invoiceListState,
            modifier = Modifier
                .fillMaxSize(),
            onSearchQueryChange = viewModel::onInvoiceSearchChange,
            onSortSelected = viewModel::onInvoiceSortSelected,
            onPeriodSelected = viewModel::onInvoicePeriodSelected,
            onCategorySelected = viewModel::onInvoiceCategorySelected,
            onInvoiceClick = { invoiceId ->
                invoiceListState.invoices.firstOrNull {
                    it.id == invoiceId
                }?.let(
                    viewModel::detailRequest
                )
            },
            onProfileClick = onProfileClick,
            onDateRangeSelected = viewModel::onInvoiceDateRangeSelected,
            onEditInvoice = onEditInvoiceClick,
            onDeleteInvoice = { invoiceId ->
                invoiceListState.invoices
                    .firstOrNull { it.id == invoiceId }?.let(viewModel::deleteRequest)
            },
            onClearFilter = viewModel::clearInvoiceFilter,
            onRetry = viewModel::retryLoading
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentAlignment = Alignment.BottomCenter
        ) {
            BottomNavigation(navController)
        }
        AnimatedVisibility(
            visible = invoiceListState.showDelete,
            enter = slideInVertically(animationSpec = tween(500)) +
                    fadeIn(animationSpec = tween(500)),
            exit = slideOutVertically(animationSpec = tween(500)) +
                    fadeOut(animationSpec = tween(500))
        ) {
            invoiceListState.selectedForDelete?.let {
                MyDeleteDialog(
                    onConfirmButton = viewModel::deleteConfirmed,
                    onDismiss = viewModel::dismissDeleteDialog
                )
            }
        }
        AnimatedVisibility(
            visible = invoiceListState.showDetail,
            enter = slideInVertically(animationSpec = tween(500)) +
                    fadeIn(animationSpec = tween(500)),
            exit = slideOutVertically(animationSpec = tween(500)) +
                    fadeOut(animationSpec = tween(500))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable(
                        interactionSource = remember {
                            MutableInteractionSource()
                        },
                        indication = null
                    ) {
                        // جلوگیری از انتقال لمس به صفحه زیرین
                        viewModel.dismissDetailButton()
                    },
                contentAlignment = Alignment.Center
            ) {
                invoiceListState.selectedForDetail?.let { invoicesEntity ->
                    MyDetailDialog(
                        invoice = invoicesEntity,
                        onDismiss = viewModel::dismissDetailButton,
                        onEdit = {
                            viewModel.dismissDetailButton()
                            onEditInvoiceClick(invoicesEntity.id)
                        },
                        onDelete = {
                            viewModel.dismissDetailButton()
                            viewModel.deleteRequest(invoicesEntity)
                        }
                    )
                }
            }
        }
    }
}