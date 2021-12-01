package com.mnasat.nashmi.courier.presentation.issueinvoice

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.image_url.imageOrderingURL
import com.google.gson.Gson
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.presentation.models.OrderType

class AttachInvoiceModel : IssueInvoiceModel() {

    var isInvoiceIssued: Boolean = false

    var invoicePictureUrl: String? = null

    var orderType: Int = OrderType.NORMAL

    var orderNumber: String? = null


    fun getOrderNumberStr(context: Context): String {
        return context.getString(R.string.order_number_).plus(orderNumber)
    }

    fun getBtnTxt(context: Context): String {
        return context.getString(if (isInvoiceIssued) R.string.reissue_invoice else R.string.issue_invoice)
    }

    fun getInvoicePictureFullUrl(): String {
        return imageOrderingURL.plus(invoicePictureUrl)
    }

    fun getPlaceHolderVisibility(): Int {
        return if (!hasUploadedPhoto()) View.VISIBLE else View.GONE
    }

    fun hasUploadedPhoto(): Boolean {
        if (!invoicePictureUrl.isNullOrEmpty() && isInvoiceIssued)
            return true

        if (!invoicePicture.isNullOrEmpty())
            return true

        return false
    }

    fun getPriceValue(): String {
        invoicePrice?.let {
            return if (it >= 0.0) it.toInt().toString() else ""
        }

        return ""
    }

    fun getInvoicePhotoVisibility(): Int {
        return if (hasUploadedPhoto()) View.VISIBLE else View.GONE
    }

    fun getBtnUploadIcon(context: Context): Drawable? {
        return AppCompatResources.getDrawable(
            context,
            if (hasUploadedPhoto()) R.drawable.ic_camera_photo_uploaded else R.drawable.ic_camera_photo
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