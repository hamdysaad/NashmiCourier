package com.mnasat.nashmi.courier.data.finance.loyalty.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.loyalty.data_source.LoyaltyRemoteDataSource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository

class LoyaltyRepositoryImpl(private val loyaltyRemoteDataSource: LoyaltyRemoteDataSource) :
    LoyaltyRepository {
    override suspend fun getMyPoints(): Resource<LoyaltyPointsModel> {
        return loyaltyRemoteDataSource.getMyPoints().map { data ->
            LoyaltyPointsModel(
                totalBalance = data?.response?.totalBalance ?: 0,
                deliveryRate = data?.response?.deliveryRate ?: 0f,
                categoryName = data?.response?.categoryName,
            )
        }
    }
}