package shgardi.finance.wallet.data.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.data_source.WalletRemoteDataSource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.UserClaimRequest
import shgardi.finance.wallet.domain.repository.WalletRepository

class WalletRepositoryImpl(private val walletRemoteDataSource: WalletRemoteDataSource) :
    WalletRepository {


    override suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?> =
        walletRemoteDataSource.getAvailableClaims()

    override suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel> {
        TODO("Not yet implemented")
    }

}