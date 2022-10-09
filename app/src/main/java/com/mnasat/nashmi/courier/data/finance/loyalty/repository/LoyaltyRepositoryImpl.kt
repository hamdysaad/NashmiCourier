package com.mnasat.nashmi.courier.data.finance.loyalty.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.loyalty.data_source.LoyaltyRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.mapBadgesItemModel
import com.mnasat.nashmi.courier.data.finance.loyalty.mapToSegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemPointModel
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

    override suspend fun getBadges(): Resource<List<BadgeItemModel>> {
        return loyaltyRemoteDataSource.getBadges().map { badgesResponse ->
            mapBadgesItemModel(badgesResponse?.response)
        }

    }

    override suspend fun redeemPoint(request: RedeemPointRequest): Resource<RedeemPointModel> {
        return loyaltyRemoteDataSource.redeemLoyaltyPoint(request).map {
            RedeemPointModel(redeemValues = it?.response?.amount ?: 0)
        }
    }

    override suspend fun getLoyaltySegments(balance: String): Resource<LoyaltySegmentsModel?> {
        return loyaltyRemoteDataSource.getLoyaltySegments().map {
            it?.mapToSegmentsModel(balance)
        }
    }
}