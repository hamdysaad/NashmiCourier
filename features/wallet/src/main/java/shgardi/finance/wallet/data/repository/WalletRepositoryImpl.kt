package shgardi.finance.wallet.data.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.data_source.WalletRemoteDataSource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.*
import shgardi.finance.wallet.domain.models.responses.CreateBankAccountRequest
import shgardi.finance.wallet.domain.repository.WalletRepository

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

    override suspend fun setBankAccountAsPrimary(request: SetBankAccAsPrimaryModel): NetworkResource<Boolean?> =
            walletRemoteDataSource.setPrimaryBankAccount(request).map {
                it?.response?.isPrimary
            }

    override suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<Boolean?> =
        walletRemoteDataSource.deleteBankAccount(request).map {
            it?.response?.isPrimary
        }

    override suspend fun createBankAccount(request: CreateBankAccountRequest): NetworkResource<Boolean> =
        walletRemoteDataSource.createBankAccount(request).map { !it?.id.isNullOrEmpty() }

    override suspend fun getBanksList(): NetworkResource<List<ActiveBankItem>?> =
        walletRemoteDataSource.getActiveBanksList().map {
            it?.response
        }

    override suspend fun getActiveCurrenciesList(): NetworkResource<List<CurrenciesResponse>?> =
        walletRemoteDataSource.getActiveCurrenciesList().map {
            it?.response
        }


}