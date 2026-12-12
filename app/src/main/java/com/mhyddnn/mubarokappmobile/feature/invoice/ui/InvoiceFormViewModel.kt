
package com.mhyddnn.mubarokappmobile.feature.invoice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceMasterData
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceOption
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoicePaymentType
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceRepository
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.NewInvoiceDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class InvoiceDetailFormState(
    val productId: Int? = null,
    val batch: String = "",
    val qty: String = "1",
    val price: String = "",
)

data class InvoiceFormUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val masterData: InvoiceMasterData = InvoiceMasterData(),
    val date: String = LocalDate.now().toString(),
    val outletId: Int? = null,
    val salesKanvasPlanId: Int? = null,
    val paymentType: String = InvoicePaymentType.CASH,
    val topDays: String = "0",
    val details: List<InvoiceDetailFormState> =
        listOf(InvoiceDetailFormState()),
    val loadError: String? = null,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val createdInvoiceId: Int? = null,
)

@HiltViewModel
class InvoiceFormViewModel @Inject constructor(
    private val repository: InvoiceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceFormUiState())
    val uiState: StateFlow<InvoiceFormUiState> = _uiState.asStateFlow()

    init {
        loadMaster()
    }

    val availablePlans: List<InvoiceOption>
        get() = _uiState.value.masterData.plans.filter {
            it.code.equals("LOADING", ignoreCase = true)
        }

    fun edit(transform: (InvoiceFormUiState) -> InvoiceFormUiState) {
        _uiState.update {
            transform(it).copy(
                errorMessage = null,
                fieldErrors = emptyMap(),
            )
        }
    }

    fun loadMaster() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                loadError = null,
            )
        }

        viewModelScope.launch {
            // Tampilkan data Room terlebih dahulu jika tersedia.
            val cached = repository.cachedMasterData()

            if (cached != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        masterData = cached,
                        loadError = null,
                    )
                }
            }

            // Tetap coba mengambil data terbaru dari server.
            when (val result = repository.getMasterData()) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            masterData = result.data,
                            loadError = null,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = if (cached == null) {
                                result.message
                            } else {
                                null
                            },
                        )
                    }
                }

                Result.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = false)
                    }
                }
            }
        }
    }

    fun addDetail() {
        _uiState.update {
            it.copy(details = it.details + InvoiceDetailFormState())
        }
    }

    fun removeDetail(index: Int) {
        _uiState.update { state ->
            if (state.details.size <= 1) {
                state
            } else {
                state.copy(
                    details = state.details.filterIndexed { i, _ ->
                        i != index
                    }
                )
            }
        }
    }

    fun updateDetail(
        index: Int,
        transform: (InvoiceDetailFormState) -> InvoiceDetailFormState,
    ) {
        _uiState.update { state ->
            state.copy(
                details = state.details.mapIndexed { i, detail ->
                    if (i == index) transform(detail) else detail
                },
                errorMessage = null,
                fieldErrors = emptyMap(),
            )
        }
    }

    fun submit() {
        val current = _uiState.value

        if (current.isSaving) return

        val errors = mutableMapOf<String, String>()

        if (current.date.isBlank() || !isValidDate(current.date)) {
            errors["date"] = "Tanggal invoice tidak valid"
        }

        if (current.outletId == null) {
            errors["outlet_id"] = "Outlet wajib dipilih"
        }

        val selectedPlan = current.masterData.plans.firstOrNull {
            it.id == current.salesKanvasPlanId
        }

        if (
            selectedPlan == null ||
            !selectedPlan.code.equals("LOADING", ignoreCase = true)
        ) {
            errors["sales_kanvas_plan_id"] =
                "Pilih plan dengan status LOADING"
        }

        if (current.paymentType !in InvoicePaymentType.selectable) {
            errors["payment_type"] = "Jenis pembayaran tidak valid"
        }

        val topDays = current.topDays.toIntOrNull()

        if (
            current.paymentType == InvoicePaymentType.TOP &&
            (topDays == null || topDays <= 0)
        ) {
            errors["top_days"] =
                "Jumlah hari TOP harus lebih dari 0"
        }

        if (current.details.isEmpty()) {
            errors["details"] =
                "Minimal satu produk harus ditambahkan"
        }

        current.details.forEachIndexed { index, detail ->
            val productKey = "details.$index.product_id"
            val qtyKey = "details.$index.qty"
            val priceKey = "details.$index.price"

            if (detail.productId == null) {
                errors[productKey] = "Produk wajib dipilih"
            }

            val qty = detail.qty.toIntOrNull()

            if (qty == null || qty <= 0) {
                errors[qtyKey] = "Jumlah harus lebih dari 0"
            }

            if (detail.price.isNotBlank()) {
                val price = detail.price.toDoubleOrNull()

                if (price == null || price < 0) {
                    errors[priceKey] = "Harga tidak valid"
                }
            }
        }

        if (errors.isNotEmpty()) {
            _uiState.update {
                it.copy(fieldErrors = errors)
            }
            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                errorMessage = null,
                fieldErrors = emptyMap(),
            )
        }

        viewModelScope.launch {
            val request = NewInvoice(
                date = current.date,
                outletId = current.outletId!!,
                salesKanvasPlanId = current.salesKanvasPlanId!!,
                paymentType = current.paymentType,
                topDays = if (
                    current.paymentType == InvoicePaymentType.TOP
                ) {
                    topDays!!
                } else {
                    0
                },
                details = current.details.map { detail ->
                    NewInvoiceDetail(
                        productId = detail.productId!!,
                        batch = detail.batch.trim()
                            .takeIf { it.isNotBlank() },
                        qty = detail.qty.toInt(),
                        price = detail.price.toDoubleOrNull(),
                    )
                },
            )

            when (val result = repository.createInvoice(request)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            createdInvoiceId = result.data.id,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.message,
                            fieldErrors = result.fieldErrors ?: emptyMap(),
                        )
                    }
                }

                Result.Loading -> Unit
            }
        }
    }

    private fun isValidDate(value: String): Boolean {
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(value)) {
            return false
        }

        return runCatching {
            LocalDate.parse(value)
        }.isSuccess
    }
}
