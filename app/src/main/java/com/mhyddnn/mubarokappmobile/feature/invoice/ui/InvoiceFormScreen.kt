
package com.mhyddnn.mubarokappmobile.feature.invoice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mhyddnn.mubarokappmobile.core.designsystem.AppDatePickerField
import com.mhyddnn.mubarokappmobile.core.designsystem.AppDropdown
import com.mhyddnn.mubarokappmobile.core.designsystem.AppPrimaryButton
import com.mhyddnn.mubarokappmobile.core.designsystem.AppScaffold
import com.mhyddnn.mubarokappmobile.core.designsystem.AppSecondaryButton
import com.mhyddnn.mubarokappmobile.core.designsystem.AppText
import com.mhyddnn.mubarokappmobile.core.designsystem.AppTextButton
import com.mhyddnn.mubarokappmobile.core.designsystem.AppTextField
import com.mhyddnn.mubarokappmobile.core.designsystem.LoadingView
import com.mhyddnn.mubarokappmobile.core.designsystem.NoticeBanner
import com.mhyddnn.mubarokappmobile.core.designsystem.SectionCard
import com.mhyddnn.mubarokappmobile.core.designsystem.StatusTone
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoicePaymentType
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceProduct

@Composable
fun InvoiceFormScreen(
    onBack: () -> Unit,
    onCreated: (Int) -> Unit,
    viewModel: InvoiceFormViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.createdInvoiceId) {
        state.createdInvoiceId?.let(onCreated)
    }

    val hasMasterData = state.masterData.let {
        it.outlets.isNotEmpty() ||
                it.products.isNotEmpty() ||
                it.plans.isNotEmpty()
    }

    AppScaffold(
        title = "Tambah Invoice",
        onBack = onBack,
    ) {
        when {
            state.isLoading && !hasMasterData -> {
                LoadingView()
            }

            state.loadError != null && !hasMasterData -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NoticeBanner(
                        text = state.loadError ?: "Gagal memuat data",
                        tone = StatusTone.Danger,
                    )

                    AppSecondaryButton(
                        text = "Coba Lagi",
                        onClick = viewModel::loadMaster,
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.isLoading && hasMasterData) {
                        NoticeBanner(
                            text = "Memperbarui data invoice...",
                            tone = StatusTone.Info,
                        )
                    }

                    state.masterData.offlineMessage?.let { message ->
                        NoticeBanner(
                            text = message,
                            tone = StatusTone.Info,
                        )
                    }

                    state.loadError?.let { message ->
                        NoticeBanner(
                            text = message,
                            tone = StatusTone.Warning,
                        )

                        AppSecondaryButton(
                            text = "Coba Lagi",
                            onClick = viewModel::loadMaster,
                        )
                    }

                    state.errorMessage?.let { message ->
                        NoticeBanner(
                            text = message,
                            tone = StatusTone.Danger,
                        )
                    }

                    SectionCard(
                        title = "Informasi Invoice",
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AppDatePickerField(
                                label = "Tanggal Invoice",
                                value = state.date,
                                onValueChange = { date ->
                                    viewModel.edit {
                                        it.copy(date = date)
                                    }
                                },
                                errorText = state.fieldErrors["date"],
                            )

                            AppDropdown(
                                label = "Outlet",
                                items = state.masterData.outlets,
                                selected = state.masterData.outlets.firstOrNull {
                                    it.id == state.outletId
                                },
                                onSelected = { selected ->
                                    viewModel.edit {
                                        it.copy(outletId = selected.id)
                                    }
                                },
                                itemLabel = { option ->
                                    option.name
                                },
                                errorText = state.fieldErrors["outlet_id"],
                            )

                            AppDropdown(
                                label = "Sales Kanvas Plan",
                                items = viewModel.availablePlans,
                                selected = viewModel.availablePlans.firstOrNull {
                                    it.id == state.salesKanvasPlanId
                                },
                                onSelected = { selected ->
                                    viewModel.edit {
                                        it.copy(
                                            salesKanvasPlanId = selected.id
                                        )
                                    }
                                },
                                itemLabel = { option ->
                                    "${option.name} (${option.code})"
                                },
                                placeholder = "Pilih plan berstatus LOADING",
                                errorText = state.fieldErrors[
                                    "sales_kanvas_plan_id"
                                ],
                            )
                        }
                    }

                    SectionCard(
                        title = "Pembayaran",
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AppDropdown(
                                label = "Jenis Pembayaran",
                                items = InvoicePaymentType.selectable,
                                selected = state.paymentType,
                                onSelected = { selected ->
                                    viewModel.edit {
                                        it.copy(
                                            paymentType = selected,
                                            topDays = if (
                                                selected == InvoicePaymentType.CASH
                                            ) {
                                                "0"
                                            } else {
                                                it.topDays
                                            },
                                        )
                                    }
                                },
                                itemLabel = { type ->
                                    when (type) {
                                        InvoicePaymentType.CASH -> "Cash"
                                        InvoicePaymentType.TOP -> "TOP (Tempo)"
                                        else -> type
                                    }
                                },
                            )

                            if (
                                state.paymentType == InvoicePaymentType.TOP
                            ) {
                                AppTextField(
                                    value = state.topDays,
                                    onValueChange = { value ->
                                        viewModel.edit {
                                            it.copy(topDays = value)
                                        }
                                    },
                                    label = "Jatuh Tempo (Hari)",
                                    placeholder = "Contoh: 30",
                                    keyboardType = KeyboardType.Number,
                                    errorText = state.fieldErrors["top_days"],
                                )
                            }
                        }
                    }

                    SectionCard(
                        title = "Detail Produk",
                        trailing = {
                            AppTextButton(
                                text = "+ Tambah",
                                onClick = viewModel::addDetail,
                            )
                        },
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            state.details.forEachIndexed { index, detail ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        AppText(
                                            text = "Produk ${index + 1}",
                                        )

                                        if (state.details.size > 1) {
                                            AppTextButton(
                                                text = "Hapus",
                                                onClick = {
                                                    viewModel.removeDetail(index)
                                                },
                                            )
                                        }
                                    }

                                    AppDropdown(
                                        label = "Produk",
                                        items = state.masterData.products,
                                        selected = state.masterData.products.firstOrNull {
                                            it.id == detail.productId
                                        },
                                        onSelected = { product ->
                                            viewModel.updateDetail(index) {
                                                it.copy(
                                                    productId = product.id
                                                )
                                            }
                                        },
                                        itemLabel = ::productLabel,
                                        errorText = state.fieldErrors[
                                            "details.$index.product_id"
                                        ],
                                    )

                                    AppTextField(
                                        value = detail.batch,
                                        onValueChange = { value ->
                                            viewModel.updateDetail(index) {
                                                it.copy(batch = value)
                                            }
                                        },
                                        label = "Batch",
                                        placeholder = "Masukkan nomor batch",
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        AppTextField(
                                            value = detail.qty,
                                            onValueChange = { value ->
                                                viewModel.updateDetail(index) {
                                                    it.copy(qty = value)
                                                }
                                            },
                                            label = "Jumlah",
                                            keyboardType = KeyboardType.Number,
                                            modifier = Modifier.weight(1f),
                                            errorText = state.fieldErrors[
                                                "details.$index.qty"
                                            ],
                                        )

                                        AppTextField(
                                            value = detail.price,
                                            onValueChange = { value ->
                                                viewModel.updateDetail(index) {
                                                    it.copy(price = value)
                                                }
                                            },
                                            label = "Harga",
                                            placeholder = "Opsional",
                                            keyboardType = KeyboardType.Decimal,
                                            modifier = Modifier.weight(1f),
                                            errorText = state.fieldErrors[
                                                "details.$index.price"
                                            ],
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AppPrimaryButton(
                        text = "Simpan Invoice",
                        onClick = viewModel::submit,
                        loading = state.isSaving,
                        enabled = !state.isSaving,
                    )
                }
            }
        }
    }
}

private fun productLabel(
    product: InvoiceProduct,
): String {
    val code = product.code?.takeIf {
        it.isNotBlank()
    }

    val name = product.name?.takeIf {
        it.isNotBlank()
    } ?: "Produk ${product.id}"

    return if (code != null) {
        "$code - $name"
    } else {
        name
    }
}
