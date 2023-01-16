package shgardi.finance.withdraw.data.repository

import com.shgardi.network.NetworkResource
import shgardi.finance.withdraw.data.data_source.WithDrawRemoteDataSource
import shgardi.finance.withdraw.domain.entity.UserClaimModel
import shgardi.finance.withdraw.domain.entity.UserClaimRequest
import shgardi.finance.withdraw.domain.repository.WithDrawRepository

class WithDrawRepositoryImpl(private val walletRemoteDataSource: WithDrawRemoteDataSource) :
    WithDrawRepository {

    override suspend fun claimMoney(request: UserClaimRequest): NetworkResource<UserClaimModel> =
        walletRemoteDataSource.claimMoney(request).map {
            UserClaimModel(
                status = it?.response?.status ?: 0,
                title = it?.response?.title ?: "",
                traceId = it?.response?.traceId ?: "",
                type = it?.response?.type ?: ""
            )
        }


}