
package com.mhyddnn.mubarokappmobile.feature.invoice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhyddnn.mubarokappmobile.core.common.Result
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.Invoice
import com.mhyddnn.mubarokappmobile.feature.invoice.domain.InvoiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InvoiceDetailUiState(
    val isLoading: Boolean = true,
    val invoice: Invoice? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class InvoiceDetailViewModel @Inject constructor(
    private val repository: InvoiceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceDetailUiState())
    val uiState: StateFlow<InvoiceDetailUiState> = _uiState.asStateFlow()

    fun load(id: Int) {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            // 1. Tampilkan data lokal terlebih dahulu.
            val cached = repository.cachedInvoice(id)

            if (cached != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        invoice = cached,
                        errorMessage = null,
                    )
                }
            }

            // 2. Coba ambil detail terbaru dari server.
            when (val result = repository.getInvoice(id)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            invoice = result.data,
                            errorMessage = null,
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (it.invoice != null) {
                                null
                            } else {
                                result.message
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
}
