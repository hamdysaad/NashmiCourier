package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import com.google.gson.Gson
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class AttachInvoiceModel : IssueInvoiceModel() {

    var isIssued: Boolean = false

    var hasUploadedPhoto: Boolean = false

    var invoicePictureUrl: String? = null

    var orderType: Int? = null

    var orderNumber: String? = null

    fun getOrderNumberStr(context: Context): String {
        return context.getString(R.string.order_number_).plus(orderNumber)
    }

    fun getPlaceHolderVisibility(): Int {
        return if (!hasUploadedPhoto) View.VISIBLE else View.GONE
    }

    fun getInvoicePhotoVisibility(): Int {
        return if (hasUploadedPhoto) View.VISIBLE else View.GONE
    }

    fun getBtnUploadIcon(context: Context): Drawable? {
        return AppCompatResources.getDrawable(
            context,
            if (hasUploadedPhoto) R.drawable.ic_camera_photo_uploaded else R.drawable.ic_camera_photo
        )
    }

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