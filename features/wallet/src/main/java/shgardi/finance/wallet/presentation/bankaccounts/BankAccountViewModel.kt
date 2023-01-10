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
import kotlinx.coroutines.launch
import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.domain.models.ActiveBankItem
import shgardi.finance.wallet.domain.models.CurrenciesResponse
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.use_case.*
import shgardi.finance.wallet.presentation.withdraw.MainBankAccountUiState
import javax.inject.Inject

@HiltViewModel
class BankAccountViewModel @Inject constructor(
    private val bankAccountUseCase: BankAccountUseCase,
    private val setBankAccountPrimaryUseCase: SetBankAccountPrimaryUseCase,
    private val createBankAccountUseCase: CreateBankAccountUseCase,
    private val getAvailableCurrenciesUseCase: GetAvailableCurrenciesUseCase,
    private val getAvailableBanksUseCase: GetAvailableBanksUseCase,
    private val deleteBankAccountUseCase: DeleteBankAccountUseCase
) : ViewModel() {

    val bankAccountsFlowState =
        MutableStateFlow<PagingData<MainBankAccountUiState>>(PagingData.empty())

    val bankListsFlowState =
        MutableStateFlow<NetworkResource<List<ActiveBankItem>?>>(NetworkResource.empty())

    val currencyListsFlowState =
        MutableStateFlow<NetworkResource<List<CurrenciesResponse>?>>(NetworkResource.empty())

    val createBankAccountsFlowState =
        MutableStateFlow<NetworkResource<Boolean?>>(NetworkResource.empty())

    val actionBankAccountsFlowState =
        MutableStateFlow<NetworkResource<Boolean?>>(NetworkResource.empty())

    fun getBankAccountsList(type: Int, coroutineScope: CoroutineScope) {
        bankAccountUseCase.getBankAccounts(Dispatchers.IO, type, coroutineScope).onEach {
            bankAccountsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun createBankAccount(request: CreateBankAccountRequest) {
        createBankAccountUseCase.invoke(Dispatchers.IO, request)
            .onEach {
                createBankAccountsFlowState.value = it
            }.launchIn(viewModelScope)
    }

    fun setPrimaryBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel(bankId)
        setBankAccountPrimaryUseCase.invoke(Dispatchers.IO, request)
            .onEach {
                actionBankAccountsFlowState.value = it
            }.launchIn(viewModelScope)
    }

    fun deleteBankAccount(bankId: String) {
        val request = SetBankAccAsPrimaryModel(bankId)
        deleteBankAccountUseCase.invoke(Dispatchers.IO, request)
            .onEach {
                actionBankAccountsFlowState.value = it
            }.launchIn(viewModelScope)
    }

    fun getAvailableCurrencies() {

        getAvailableCurrenciesUseCase.invoke(Dispatchers.IO)
            .onEach {
                currencyListsFlowState.value = it
            }.launchIn(viewModelScope)
    }

    fun getActiveBanks() {
        getAvailableBanksUseCase.invoke(Dispatchers.IO)
            .onEach {
                bankListsFlowState.value = it
            }.launchIn(viewModelScope)
    }


}