package shgardi.finance.wallet.data.data_source

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import shgardi.finance.wallet.data.api_services.WalletServices
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.domain.models.BankAccountsResponse
import shgardi.finance.wallet.domain.models.MakeBankAsPrimaryResponse
import shgardi.finance.wallet.domain.models.SetBankAccAsPrimaryModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.lib.wallet.domain.entity.responses.GetUserClaimResponse
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val apiService: WalletServices
) {
    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?> =
        remoteDataLayerOf { apiService.getAvailableClaims() }.run()


    suspend fun getBankAccount(
        PageIndex: Int, PageSize: Int
    ): NetworkResource<BankAccountsResponse?> = remoteDataLayerOf {
        apiService.getBankAccount(PageIndex, PageSize)
    }.run()

    suspend fun setPrimaryBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<MakeBankAsPrimaryResponse?> =
        remoteDataLayerOf {
            apiService.setPrimaryBankAccount(request)
        }.run()

    suspend fun deleteBankAccount(request: SetBankAccAsPrimaryModel): NetworkResource<MakeBankAsPrimaryResponse?> =
        remoteDataLayerOf {
            apiService.deleteBankAccount(request)
        }.run()

    suspend fun makeClaimMoneyRequest(request: UserClaimRequest) : NetworkResource<GetUserClaimResponse?> =
        remoteDataLayerOf { apiService.makeClaimMoneyRequest(request) }.run()

}