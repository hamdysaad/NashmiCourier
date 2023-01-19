package shgardi.finance.wallet.domain.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.*
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.models.responses.GetActiveCurrenciesList

interface WalletRepository {

    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?>
    suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel?>
    suspend fun getBankAccount(PageIndex: Int,PageSize: Int): NetworkResource<List<BankAccountModel>>
    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<Boolean?>
    suspend fun createBankAccount(request: CreateBankAccountRequest): NetworkResource<Boolean>
    suspend fun getBanksList() : NetworkResource<List<ActiveBankItem>?>
    suspend fun getActiveCurrenciesList() : NetworkResource<List<CurrenciesResponse>?>
    suspend fun setBankAccountAsPrimary(request: SetBankAccAsPrimaryModel) : NetworkResource<Boolean?>

}