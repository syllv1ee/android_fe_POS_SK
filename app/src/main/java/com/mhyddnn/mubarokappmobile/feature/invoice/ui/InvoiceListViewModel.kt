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

data class InvoiceListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val invoices: List<Invoice> = emptyList(),
    val errorMessage: String? = null,
)

@HiltViewModel
class InvoiceListViewModel @Inject constructor(
    private val repository: InvoiceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceListUiState())
    val uiState: StateFlow<InvoiceListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (_uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            fetch()
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        _uiState.update {
            it.copy(
                isRefreshing = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            fetch()
        }
    }

    private suspend fun fetch() {
        when (
            val result = repository.getInvoices(
                page = 1,
                limit = 20,
            )
        ) {
            is Result.Success -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        invoices = result.data.items,
                        errorMessage = null,
                    )
                }
            }

            is Result.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = result.message,
                    )
                }
            }

            Result.Loading -> Unit
        }
    }
}