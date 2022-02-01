package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.extractDateFinal
import com.mnasat.nashmi.courier.presentation.utiles.USER_IMAGE
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import org.koin.core.KoinComponent
import org.koin.core.inject

class IdentityDialog : KoinComponent {
    var dialog: Dialog? = null
    var context: Context? = null
    var ivCancel: ImageView? = null
    var tvCourierName: TextView? = null
    var tvCourierId: TextView? = null
    var tvDate: TextView? = null
    var tvStatus: TextView? = null
    var ivStatus: ImageView? = null
    var ivProfileIdentity: ImageView? = null
    val profilePref by inject<ProfilePref>()

    init {

    }

    fun showDialog(activity: Activity, isActive: Boolean) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.identity_layout)
        dialog?.setCancelable(true)
        val user = profilePref.getUserInfo()

        tvCourierName = dialog?.findViewById(R.id.tvCourierName)
        tvCourierId = dialog?.findViewById(R.id.tvIdentityNumber)
        tvDate = dialog?.findViewById(R.id.tvDateIdentity)
        tvStatus = dialog?.findViewById(R.id.tvStatusIdentity)
        ivStatus = dialog?.findViewById(R.id.ivStatusIdentity)
        ivCancel = dialog?.findViewById(R.id.ic_cancel_id)
        ivProfileIdentity = dialog?.findViewById(R.id.ivProfileIdentity)

        ivCancel?.setOnClickListener {
            dialog?.dismiss()
        }

        if (isActive) {
            tvStatus?.text = activity.getString(R.string.active)
            ivStatus?.setImageResource(R.drawable.ic_success)
        } else {
            tvStatus?.text = activity.getString(R.string.inactive)
            ivStatus?.setImageResource(R.drawable.icon_material_do_not_disturb_on)

        }



        tvCourierName!!.text = user.name
        tvDate!!.text = extractDateFinal()
        if (user.nationalId?.isEmpty() == true || user.nationalId?.length != 10) {
            doToast(activity, activity.getString(R.string.update_national_id))
            tvCourierId!!.text = ""

        } else {
            tvCourierId!!.text = user.nationalId

        }

        //setImage(FastSave.getInstance().getString(USER_IMAGE, ""), ivProfileIdentity!!, activity)

        Log.d("TestingImage", "dialog " + user.profilePicturePath)
        Log.d("TestingImage", "dialog " + FastSave.getInstance().getString(USER_IMAGE, ""))
       setImage(user.profilePictureUrl,  ivProfileIdentity!!, activity)


        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()
    }


}