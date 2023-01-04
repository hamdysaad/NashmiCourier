package shgardi.finance.wallet.domain.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.presentation.withdraw.BankAccountModel

interface WalletRepository {

    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?>
    suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel>
    suspend fun getBankAccount(PageIndex: Int,PageSize: Int): NetworkResource<List<BankAccountModel>>
    suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel>
    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel>

}