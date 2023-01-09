package shgardi.finance.wallet.data.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.data_source.WalletRemoteDataSource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.models.mapBankAccountsResult
import shgardi.finance.wallet.domain.models.mapToClaimResponse
import shgardi.finance.wallet.domain.repository.WalletRepository
import shgardi.finance.wallet.domain.models.BankAccountModel

class WalletRepositoryImpl(private val walletRemoteDataSource: WalletRemoteDataSource) :
    WalletRepository {


    override suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?> =
        walletRemoteDataSource.getAvailableClaims()

    override suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel?> =
        walletRemoteDataSource.makeClaimMoneyRequest(request).map {
            it?.response?.mapToClaimResponse()
        }


    override suspend fun getBankAccount(
        PageIndex: Int,
        PageSize: Int
    ): NetworkResource<List<BankAccountModel>> =
        walletRemoteDataSource.getBankAccount(PageIndex, PageSize).map {
            mapBankAccountsResult(it?.response?.bankItems)
        }


    override suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel> {
        TODO("Not yet implemented")
    }

    override suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<BankAccountModel> {
        TODO("Not yet implemented")
    }

}