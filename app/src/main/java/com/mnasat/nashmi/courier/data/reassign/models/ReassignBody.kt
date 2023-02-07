package com.mnasat.nashmi.courier.data.reassign.models

data class ReassignBody(
    val generalReasonId: String="",
    val id: String="",
    val orderId: String="",
    val requestNote: String="",
    val requestStatus: Int=1,
    val reviewNote: String=""
)