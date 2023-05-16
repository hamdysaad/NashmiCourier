package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.bumptech.glide.Glide
import com.mnasat.nashmi.courier.databinding.UserInfoDialogLayoutBinding
import com.mnasat.nashmi.courier.presentation.models.BuyerInfoModel
import com.mnasat.nashmi.courier.presentation.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.PHOTO_URL
import com.shgardi.basecore.data.utils.images.imageIdentityURL


class InfoDialog {

    var dialog: Dialog? = null
    var context: Context? = null

    var user: BuyerInfoModel? = null
    lateinit var btnConfirm: LinearLayout
    lateinit var btnCancel: TextView

    private lateinit var mListener: UserDialogListener


    fun showDialog(context: Context, listener: UserDialogListener) {

        val binding = UserInfoDialogLayoutBinding.inflate(
            LayoutInflater.from(context), null, false
        )
        dialog = Dialog(context)
        this.context = context
        dialog?.window?.setGravity(Gravity.TOP)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(binding.root)

        dialog?.setCancelable(true)


        mListener = listener

        btnConfirm = binding.btnCallUser
        btnCancel = binding.btnCancelUserDialog

        binding.includeDriverProfilePicLayout.userProfileImage.setOnClickListener {
            if (!user!!.profilePictureUrl.isNullOrEmpty()) {
                context.startActivity(
                    Intent(context, PhotoViewActivity::class.java).putExtra(
                        PHOTO_URL, imageIdentityURL.plus(user!!.profilePictureUrl)
                    )
                )
            }
        }

        btnConfirm.setOnClickListener {
            dialog?.dismiss()
            if (!user!!.phoneNumber.isNullOrEmpty()) {
                user?.phoneNumber?.let { it1 -> listener.onDialogConfirmed(it1) }
            }
        }
        btnCancel.setOnClickListener {
            dialog?.dismiss()
        }


        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialog?.show()

        dialog?.setOnDismissListener {
            listener.onDialogDismissed()
        }

        binding.tvUserName.text = user?.fullName
        binding.tvUserPhone.text = user?.phoneNumber
        if (!user?.profilePictureUrl.isNullOrEmpty()) {
            Glide.with(context).load(imageIdentityURL.plus(user?.profilePictureUrl))
                .into(binding.includeDriverProfilePicLayout.userProfileImage)
        }
    }

    interface UserDialogListener {
        fun onDialogDismissed()
        fun onDialogConfirmed(phoneNumber: String)
    }
}
