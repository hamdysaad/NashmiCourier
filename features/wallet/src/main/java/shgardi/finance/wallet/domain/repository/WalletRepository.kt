package shgardi.finance.wallet.domain.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.wallet.data.dto.AvailableClaimsResponse
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.finance.wallet.domain.models.UserClaimRequest

interface WalletRepository {
    suspend fun getAvailableClaims(): NetworkResource<AvailableClaimsResponse?>
    suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel>

}