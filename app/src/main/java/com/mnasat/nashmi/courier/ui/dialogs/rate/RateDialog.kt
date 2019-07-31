package com.mnasat.nashmi.courier.ui.dialogs.rate

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.utilis.CLIENT_DATA


class RateDialog {

    interface RateDialogListener {
        fun onSendRate(rateInfo: RateInfo)
    }


    var dialog: Dialog? = null
    lateinit var rateInfo: RateInfo
    private lateinit var btnSend: Button
    private lateinit var mListener: RateDialogListener
    private var etNotes: EditText? = null
    private var ratebar: RatingBar? = null
    private var ivImage: ImageView? = null
    private var tvName: TextView? = null
    private var tvError: TextView? = null
    val imageBaseUrl = ApiUrls.BASE_URL + "identity/"


    // use singleton design pattern to create single instance of RetrofitClient for the app

    companion object{
    @SuppressLint("StaticFieldLeak")
    private var rateDialog: RateDialog? = null

    val instance: RateDialog?
            get() {
                if (rateDialog == null) {
                    rateDialog = RateDialog()
                }
                return rateDialog
            }
    }


    fun showDialog(context: Activity, listener: RateDialogListener) {
        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_rate)
        dialog?.setCancelable(true)
        rateInfo = RateInfo()
        mListener = listener
        btnSend = dialog!!.findViewById(R.id.btn_send_rate)
        etNotes = dialog!!.findViewById(R.id.et_notes_rate)
        ratebar = dialog!!.findViewById(R.id.rateBar_rate)
        ivImage = dialog!!.findViewById(R.id.iv_driver_image_rate)
        tvName = dialog!!.findViewById(R.id.tv_driver_name_rate)
        tvError = dialog!!.findViewById(R.id.tvError)

        btnSend.setOnClickListener {
            if ((ratebar!!.rating < 3 || ratebar!!.rating == 3f) && etNotes!!.text.toString().isEmpty()) {
                tvError!!.visibility = View.VISIBLE
            }
            else if ((ratebar!!.rating < 3 || ratebar!!.rating == 3f) && etNotes!!.text.toString().isNotEmpty()){
                sendRate()
            }
            else {
                sendRate()
            }
        }


        etNotes!!.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (etNotes!!.text.toString().trim().isNotEmpty())
                    tvError!!.visibility = View.GONE
            }

        })

        ratebar!!.setOnRatingBarChangeListener { ratingBar, rating, fromUser ->
            btnSend.isEnabled = rating > 0f
        }

        val orderState = FastSave.getInstance().getObject(CLIENT_DATA, Response::class.java)
        if (orderState.user != null) {
            tvName!!.text = orderState.user.fullName

            val options = RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.ic_logo)
            Glide
                    .with(context)
                    .load(imageBaseUrl+orderState.user.profilePictureUrl)
                    .apply(options)
                    .into(ivImage)
        }

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()

    }

    fun sendRate(){
        rateInfo.notes = etNotes!!.text.toString()
        rateInfo.rate = ratebar!!.rating
        mListener.onSendRate(rateInfo)
//        dialog!!.dismiss()
        dismissRateDialog()
    }

    fun isShowing() : Boolean{
       return dialog!!.isShowing
    }

    fun dismissRateDialog() {
        dialog?.dismiss()
        rateDialog = null
    }


}