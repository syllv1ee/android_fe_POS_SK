
package com.mhyddnn.mubarokappmobile.feature.invoice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.AppIcon
import com.mhyddnn.mubarokappmobile.core.designsystem.AppIconButton
import com.mhyddnn.mubarokappmobile.core.designsystem.AppScaffold
import com.mhyddnn.mubarokappmobile.core.designsystem.AppText
import com.mhyddnn.mubarokappmobile.core.designsystem.EmptyView
import com.mhyddnn.mubarokappmobile.core.designsystem.ErrorView
import com.mhyddnn.mubarokappmobile.core.designsystem.ListItemCard
import com.mhyddnn.mubarokappmobile.core.designsystem.LoadingView
import com.mhyddnn.mubarokappmobile.core.designsystem.RefreshableBox
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusChip
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

@Composable
fun InvoiceListScreen(
    onBack: () -> Unit,
    onInvoiceClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: InvoiceListViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val colors = AppTheme.colors

    AppScaffold(
        title = "Invoice",
        onBack = onBack,
        actions = {
            AppIconButton(onClick = onAddClick) {
                AppIcon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah invoice",
                    tint = colors.onPrimary,
                )
            }
        },
    ) {
        when {
            state.isLoading && state.invoices.isEmpty() -> {
                LoadingView(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                )
            }

            state.errorMessage != null && state.invoices.isEmpty() -> {
                ErrorView(
                    message = state.errorMessage.orEmpty(),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                    onRetry = viewModel::load,
                )
            }

            state.invoices.isEmpty() -> {
                EmptyView(
                    message = "Belum ada data invoice",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.background),
                )
            }

            else -> {
                InvoiceListContent(
                    invoices = state.invoices,
                    isRefreshing = state.isRefreshing,
                    onRefresh = viewModel::refresh,
                    onInvoiceClick = onInvoiceClick,
                )
            }
        }
    }
}

@Composable
private fun InvoiceListContent(
    invoices: List<Invoice>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onInvoiceClick: (Int) -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AppText(
                text = "Daftar Invoice",
                style = typography.titleSmall,
                color = colors.onBackground,
            )

            AppText(
                text = "Kelola dan pantau transaksi invoice outlet.",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }

        AppText(
            text = "${invoices.size} invoice ditemukan",
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )

        RefreshableBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 2.dp,
                    bottom = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = invoices,
                    key = { it.id },
                ) { invoice ->
                    InvoiceListItem(
                        invoice = invoice,
                        onClick = {
                            onInvoiceClick(invoice.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceListItem(
    invoice: Invoice,
    onClick: () -> Unit,
) {
    val paymentLabel = when (invoice.paymentType) {
        "CASH" -> "Tunai"
        "TOP" -> "Tempo"
        else -> invoice.paymentType ?: "-"
    }

    val outletName = invoice.outlet?.name
        ?.takeIf { it.isNotBlank() }
        ?: "Outlet #${invoice.outletId}"

    val invoiceNumber = invoice.invoiceNo
        ?.takeIf { it.isNotBlank() }
        ?: "Invoice #${invoice.id}"

    val paymentTone = when (invoice.paymentType) {
        "CASH" -> StatusTone.Success
        "TOP" -> StatusTone.Info
        else -> StatusTone.Neutral
    }

    val syncStatus = invoice.syncStatus.uppercase()

    val syncLabel = when (syncStatus) {
        "PENDING" -> "Menunggu sinkronisasi"
        "FAILED" -> "Gagal sinkronisasi"
        else -> null
    }

    val syncTone = when (syncStatus) {
        "PENDING" -> StatusTone.Info
        "FAILED" -> StatusTone.Danger
        else -> StatusTone.Neutral
    }

    val formattedDate = invoice.date?.let {
        runCatching {
            Formatters.displayIsoDate(it)
        }.getOrDefault(it)
    } ?: "-"

    ListItemCard(
        title = invoiceNumber,
        subtitle = "$outletName • $formattedDate",
        trailingValue = Formatters.rupiah(invoice.total.toLong()),
        trailingLabel = "Total invoice",
        chips = {
            StatusChip(
                text = paymentLabel,
                tone = paymentTone,
            )

            if (syncLabel != null) {
                StatusChip(
                    text = syncLabel,
                    tone = syncTone,
                )
            }
        },
        onClick = onClick,
    )
}
