package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.android.parcel.RawValue

@Parcelize
data class LoyaltySegmentsModel(
    val activeSegments: @RawValue List<LoyaltySegmentModel>? = listOf(),
    val notActiveSegments: @RawValue List<LoyaltySegmentModel>? = listOf()
) : Parcelable

@Parcelize
data class LoyaltySegmentModel(val id: String, val shgardiPoints: String, val value: Int) :
    Parcelable