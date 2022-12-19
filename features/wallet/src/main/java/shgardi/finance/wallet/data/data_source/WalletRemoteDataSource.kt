package shgardi.finance.wallet.data.data_source

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import shgardi.finance.wallet.data.api_services.WalletServices
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val apiService: WalletServices
) {
    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?> =
        remoteDataLayerOf { apiService.getAvailableClaims() }.run()


}