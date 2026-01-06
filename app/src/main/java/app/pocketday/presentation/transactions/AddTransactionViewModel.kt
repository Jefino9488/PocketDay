package app.pocketday.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.pocketday.domain.model.Transaction
import app.pocketday.domain.model.TransactionCategory
import app.pocketday.domain.model.TransactionConfidence
import app.pocketday.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTransactionUiState(
    val amount: String = "",
    val category: TransactionCategory = TransactionCategory.LUNCH,
    val note: String = "",
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    fun updateAmount(amount: String) {
        // Only allow valid numeric input
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.value = _uiState.value.copy(amount = amount, error = null)
        }
    }

    fun updateCategory(category: TransactionCategory) {
        _uiState.value = _uiState.value.copy(category = category)
    }

    fun updateNote(note: String) {
        _uiState.value = _uiState.value.copy(note = note)
    }

    fun saveTransaction() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()

        if (amount == null || amount <= 0) {
            _uiState.value = state.copy(error = "Please enter a valid amount")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, error = null)

            try {
                val transaction = Transaction(
                    amount = amount,
                    description = state.note.ifBlank { null },
                    category = state.category,
                    timestamp = System.currentTimeMillis(),
                    confidence = TransactionConfidence.MANUAL_CONFIRMED,
                    isDebit = true
                )

                transactionRepository.addTransaction(transaction)
                _uiState.value = state.copy(isSaving = false, isSuccess = true)
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isSaving = false,
                    error = e.message ?: "Failed to save transaction"
                )
            }
        }
    }
}
