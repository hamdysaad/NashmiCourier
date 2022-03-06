package com.mnasat.nashmi.courier.domain.models.segment_reward

import androidx.annotation.Keep

@Keep
data class SegmentReward(
    var progress: Int = 0,
    var order_count: String = "",
    var reward_price: String = ""
)