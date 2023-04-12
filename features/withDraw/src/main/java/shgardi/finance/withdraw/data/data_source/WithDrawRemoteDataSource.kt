package shgardi.finance.withdraw.data.data_source

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import shgardi.finance.withdraw.data.api_service.WithDrawServices
import shgardi.finance.withdraw.data.dto.GetUserClaimResponse
import shgardi.finance.withdraw.domain.entity.UserClaimRequest
import javax.inject.Inject

class WithDrawRemoteDataSource @Inject constructor(
    private val apiService: WithDrawServices
) {
    suspend fun claimMoney(request: UserClaimRequest): NetworkResource<GetUserClaimResponse?> =
        remoteDataLayerOf { apiService.claimMoney(request) }.run()


}