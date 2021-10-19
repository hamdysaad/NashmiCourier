package com.mnasat.nashmi.courier.presentation.issueinvoice

import com.google.gson.Gson
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class AttachInvoiceModel : IssueInvoiceModel() {

    var isIssued: Boolean = false

    var invoicePictureUrl: String? = null

    override fun toString(): String {
        return Gson().toJson(this)
    }

    companion object {

        fun toModel(string: String?): AttachInvoiceModel? {

            return try {
                Gson().fromJson(string, AttachInvoiceModel::class.java)
            } catch (ex: Exception) {
                ex.printStackTrace()
                null
            }
        }
    }
}