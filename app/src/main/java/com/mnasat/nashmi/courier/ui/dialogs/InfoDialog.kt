package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.model.newDriverStateResponse.BuyerInfo
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.utilis.PHOTO_URL
import com.mnasat.nashmi.courier.utilis.identityURL
import kotlinx.android.synthetic.main.user_info_dialog_layout.*
import kotlinx.android.synthetic.main.user_profile_image.*


class InfoDialog(fragment: Fragment) {

    var dialog: Dialog? = null
    var context: Context? = null
    var fragment: Fragment? = null

     var user: BuyerInfo ?= null
    lateinit var btnConfirm: LinearLayout
    lateinit var btnCancel: TextView

    private lateinit var mListener: UserDialogListener

    init {
        this.fragment = fragment
    }

    fun showDialog(context: Context, listener: UserDialogListener) {

        dialog = Dialog(context)
        this.context = context
        dialog?.window?.setGravity(Gravity.TOP)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.user_info_dialog_layout)

        dialog?.setCancelable(true)


        mListener = listener

        btnConfirm = dialog?.btnCallUser!!
        btnCancel = dialog?.btnCancelUserDialog!!

        dialog?.user_profile_image?.setOnClickListener {
            if (!user!!.profilePictureUrl.isNullOrEmpty()) {
                context.startActivity(Intent(context, PhotoViewActivity::class.java)
                        .putExtra(PHOTO_URL, identityURL.plus(user!!.profilePictureUrl)))
            }
        }

        btnConfirm.setOnClickListener {
            dialog?.dismiss()
            if (!user!!.phoneNumber.isNullOrEmpty()) {
                listener.onDialogConfirmed(user!!.phoneNumber)
            }
        }
        btnCancel.setOnClickListener {
            dialog?.dismiss()
        }


        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialog?.show()

        dialog?.setOnDismissListener {
            listener.onDialogDismissed()
        }

        setUserInfo(user)
    }

    interface UserDialogListener {
        fun onDialogDismissed()
        fun onDialogConfirmed(phoneNumber: String?)
    }


    fun setUserInfo(user: BuyerInfo?) {
        dialog?.tv_user_name?.text = user?.fullName
        dialog?.tv_user_phone?.text = user?.phoneNumber
        if (!user?.profilePictureUrl.isNullOrEmpty()) {
            Glide.with(context!!).load(identityURL.plus(user?.profilePictureUrl)).into(dialog?.user_profile_image!!)
        }
    }
}
