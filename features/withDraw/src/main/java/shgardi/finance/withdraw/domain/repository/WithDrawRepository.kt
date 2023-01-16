package shgardi.finance.withdraw.domain.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.withdraw.domain.entity.UserClaimModel
import shgardi.finance.withdraw.domain.entity.UserClaimRequest

interface WithDrawRepository {
    suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel>

}