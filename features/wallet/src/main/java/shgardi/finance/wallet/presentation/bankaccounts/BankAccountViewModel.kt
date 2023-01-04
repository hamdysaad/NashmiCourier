package shgardi.finance.wallet.presentation.bankaccounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import shgardi.finance.SELECT_BANK_ACCOUNT_WITH_DRAW
import shgardi.finance.wallet.domain.use_case.BankAccountUseCase
import shgardi.finance.wallet.presentation.withdraw.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.MainBankAccountUiState
import javax.inject.Inject

@HiltViewModel
class BankAccountViewModel @Inject constructor(
    private val bankAccountUseCase: BankAccountUseCase
) : ViewModel() {

    val bankAccountsFlowState =
        MutableStateFlow<PagingData<MainBankAccountUiState>>(PagingData.empty())

    val actionBankAccountsFlowState =
        MutableStateFlow<NetworkResource<BankAccountModel>>(NetworkResource.empty())

    fun getBankAccountsList(type: Int , coroutineScope: CoroutineScope) {
        bankAccountUseCase.getBankAccounts(Dispatchers.IO, type, coroutineScope).onEach {
            bankAccountsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

}