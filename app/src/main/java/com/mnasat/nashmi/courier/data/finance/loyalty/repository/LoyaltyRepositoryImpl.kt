package com.mnasat.nashmi.courier.data.finance.loyalty.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.loyalty.*
import com.mnasat.nashmi.courier.data.finance.loyalty.data_source.LoyaltyRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemPointModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository

class LoyaltyRepositoryImpl(private val loyaltyRemoteDataSource: LoyaltyRemoteDataSource) :
    LoyaltyRepository {

    override suspend fun getMyPoints(): Resource<LoyaltyPointsModel> {
        return loyaltyRemoteDataSource.getMyPoints().map { data ->
            LoyaltyPointsModel(
                totalBalance = data?.response?.totalBalance ?: 0,
                deliveryRate = data?.response?.deliveryRate?.toInt() ?: 0,
                categoryName = data?.response?.categoryName,
                imageUrl = data?.response?.imageUrl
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

    override suspend fun getLoyaltySegments(balance: String): Resource<List<RedeemOptionsModel>> {
        return loyaltyRemoteDataSource.getLoyaltySegments().map { redeemOptionsResponse ->
            mapToSegmentsModel(redeemOptionsResponse, balance)
        }
    }

    override suspend fun getAvailablePoints(pageIndex: Int): Resource<List<PointHistoryItemModel>> {
        return loyaltyRemoteDataSource.getAvailablePoints(pageIndex).map { data ->
            mapUserAvailablePointsHistoryResult(data?.response?.items)
        }
    }

    override suspend fun getUsedPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>> {
        return loyaltyRemoteDataSource.getUsedPoints(pageIndex).map { response ->
            mapUserUsedPointsHistoryResult(response)
        }
    }

    override suspend fun getExpiredPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>> {
        return loyaltyRemoteDataSource.getExpiredPoints(pageIndex).map { response ->
            mapUserExpiredPointsHistoryResult(response)
        }
    }

}