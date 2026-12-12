
package com.mhyddnn.mubarokappmobile.feature.invoice.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mhyddnn.mubarokappmobile.core.common.Formatters
import com.mhyddnn.mubarokappmobile.core.designsystem.AppScaffold
import com.mhyddnn.mubarokappmobile.core.designsystem.ErrorView
import com.mhyddnn.mubarokappmobile.core.designsystem.LabeledRow
import com.mhyddnn.mubarokappmobile.core.designsystem.LoadingView
import com.mhyddnn.mubarokappmobile.core.designsystem.SectionCard
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusChip
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme
import com.mhyddnn.mubarokappmobile.ui.theme.MubarokAppTheme

@Composable
fun InvoiceDetailScreen(
    invoiceId: Int,
    onBack: () -> Unit,
    viewModel: InvoiceDetailViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(invoiceId) {
        viewModel.load(invoiceId)
    }

    AppScaffold(
        title = "Detail Invoice",
        onBack = onBack,
    ) {
        when {
            state.isLoading -> {
                LoadingView(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background),
                )
            }

            state.errorMessage != null && state.invoice == null -> {
                ErrorView(
                    message = state.errorMessage.orEmpty(),
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background),
                    onRetry = { viewModel.load(invoiceId) },
                )
            }

            state.invoice != null -> {
                InvoiceDetailContent(
                    invoice = state.invoice,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background),
                )
            }
        }
    }
}

@Composable
private fun InvoiceDetailContent(
    invoice: Invoice,
    modifier: Modifier = Modifier,
) {
    val paymentLabel = when (invoice.paymentType) {
        "CASH" -> "Tunai"
        "TOP" -> "Tempo"
        else -> invoice.paymentType ?: "-"
    }

    val paymentTone = when (invoice.paymentType) {
        "CASH" -> StatusTone.Success
        "TOP" -> StatusTone.Info
        else -> StatusTone.Neutral
    }

    val syncStatus = invoice.syncStatus.uppercase()

    val syncLabel = when (syncStatus) {
        "PENDING" -> "Menunggu sinkronisasi"
        "FAILED" -> "Gagal sinkronisasi"
        else -> "Tersinkronisasi"
    }

    val syncTone = when (syncStatus) {
        "PENDING" -> StatusTone.Info
        "FAILED" -> StatusTone.Danger
        else -> StatusTone.Success
    }

    val invoiceNumber = invoice.invoiceNo
        ?.takeIf { it.isNotBlank() }
        ?: "Invoice #${invoice.id}"

    val outletName = invoice.outlet?.name
        ?.takeIf { it.isNotBlank() }
        ?: "Outlet #${invoice.outletId}"

    val formattedDate = invoice.date?.let {
        runCatching {
            Formatters.displayIsoDate(it)
        }.getOrDefault(it)
    } ?: "-"

    val formattedDueDate = invoice.dueDate?.let {
        runCatching {
            Formatters.displayIsoDate(it)
        }.getOrDefault(it)
    } ?: "-"

    // CASH dianggap langsung lunas.
    // TOP dihitung berdasarkan seluruh pembayaran yang tercatat.
    val totalPaid = when (invoice.paymentType) {
        "CASH" -> invoice.total
        else -> invoice.payments.sumOf { it.amount }
    }.coerceIn(0.0, invoice.total.coerceAtLeast(0.0))

    val remaining = (invoice.total - totalPaid).coerceAtLeast(0.0)
    val isPaidOff = remaining <= 0.0

    val paymentStatusLabel = if (isPaidOff) {
        "Lunas"
    } else {
        "Belum Lunas"
    }

    val paymentStatusTone = if (isPaidOff) {
        StatusTone.Success
    } else {
        StatusTone.Info
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(title = "Informasi Invoice") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LabeledRow(
                    label = "Nomor invoice",
                    value = invoiceNumber,
                )

                LabeledRow(
                    label = "Tanggal invoice",
                    value = formattedDate,
                )

                LabeledRow(
                    label = "Outlet",
                    value = outletName,
                )

                LabeledRow(
                    label = "Kode outlet",
                    value = invoice.outlet?.code ?: "-",
                )

                LabeledRow(
                    label = "ID Sales Kanvas Plan",
                    value = invoice.salesKanvasPlanId?.toString() ?: "-",
                )
            }
        }

        SectionCard(title = "Informasi Pembayaran") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LabeledRow(
                    label = "Jenis pembayaran",
                    value = paymentLabel,
                )

                StatusChip(
                    text = paymentLabel,
                    tone = paymentTone,
                )

                StatusChip(
                    text = syncLabel,
                    tone = syncTone,
                )

                if (invoice.paymentType == "TOP") {
                    LabeledRow(
                        label = "Jangka waktu TOP",
                        value = "${invoice.topDays ?: 0} hari",
                    )

                    LabeledRow(
                        label = "Tanggal jatuh tempo",
                        value = formattedDueDate,
                    )
                }
            }
        }

        SectionCard(title = "Detail Produk") {
            if (invoice.details.isEmpty()) {
                LabeledRow(
                    label = "Produk",
                    value = "Tidak ada detail produk",
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    invoice.details.forEachIndexed { index, detail ->
                        val productName = detail.product?.name
                            ?.takeIf { it.isNotBlank() }
                            ?: "Produk #${detail.productId}"

                        val productCode = detail.product?.code ?: "-"
                        val productUnit = detail.product?.unit ?: ""

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LabeledRow(
                                label = "Produk ${index + 1}",
                                value = productName,
                            )

                            LabeledRow(
                                label = "Kode produk",
                                value = productCode,
                            )

                            LabeledRow(
                                label = "Batch",
                                value = detail.batch ?: "-",
                            )

                            LabeledRow(
                                label = "Jumlah",
                                value = if (productUnit.isNotBlank()) {
                                    "${detail.qty} $productUnit"
                                } else {
                                    detail.qty.toString()
                                },
                            )

                            LabeledRow(
                                label = "Harga satuan",
                                value = Formatters.rupiah(detail.price.toLong()),
                            )

                            LabeledRow(
                                label = "Subtotal",
                                value = Formatters.rupiah(detail.subtotal.toLong()),
                            )
                        }
                    }
                }
            }
        }

        SectionCard(title = "Total Transaksi") {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LabeledRow(
                    label = "Total invoice",
                    value = Formatters.rupiah(invoice.total.toLong()),
                )

                LabeledRow(
                    label = "Total pembayaran",
                    value = Formatters.rupiah(totalPaid.toLong()),
                )

                if (invoice.paymentType == "TOP") {
                    LabeledRow(
                        label = "Sisa piutang",
                        value = Formatters.rupiah(remaining.toLong()),
                    )
                }

                StatusChip(
                    text = paymentStatusLabel,
                    tone = paymentStatusTone,
                )
            }
        }

        if (invoice.payments.isNotEmpty()) {
            SectionCard(title = "Riwayat Pembayaran") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    invoice.payments.forEachIndexed { index, payment ->
                        val paymentDate = payment.date?.let {
                            runCatching {
                                Formatters.displayIsoDate(it)
                            }.getOrDefault(it)
                        } ?: "-"

                        LabeledRow(
                            label = "Pembayaran ${index + 1}",
                            value = Formatters.rupiah(payment.amount.toLong()),
                        )

                        LabeledRow(
                            label = "Tanggal pembayaran",
                            value = paymentDate,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Terang")
@Preview(
    name = "Gelap",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun InvoiceDetailPreview() {
    val invoice = Invoice(
        id = 1,
        invoiceNo = "INV-2026-0001",
        date = "2026-12-05",
        outletId = 1,
        salesKanvasPlanId = 1,
        paymentType = "TOP",
        topDays = 14,
        dueDate = "2026-12-19",
        total = 150000.0,
        outlet = com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOutlet(
            id = 1,
            code = "OUT-001",
            name = "Toko Maju Jaya",
        ),
        details = emptyList(),
    )

    MubarokAppTheme {
        AppScaffold(
            title = "Detail Invoice",
            onBack = {},
        ) {
            InvoiceDetailContent(
                invoice = invoice,
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppTheme.colors.background),
            )
        }
    }
}
