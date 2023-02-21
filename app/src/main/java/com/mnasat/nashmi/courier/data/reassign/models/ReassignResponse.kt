package com.mnasat.nashmi.courier.data.reassign.models

data class ReassignResponse(
    val createdAt: String,
    val generalReasonId: String,
    val id: String,
    val orderId: String,
    val orderNumber: String,
    val reasonAr: String,
    val reasonEn: String,
    val rejectReasonId: String,
    val requestNote: String,
    val requestStatus: String,
    val reviewNote: String,
    val userType: String
)