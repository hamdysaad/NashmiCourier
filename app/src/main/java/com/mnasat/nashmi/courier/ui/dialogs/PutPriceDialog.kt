package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatFragment
import com.mnasat.nashmi.courier.utilis.askForWriteToExternalStoragePermission
import pl.aprilapps.easyphotopicker.EasyImage
import pl.tajchert.nammu.Nammu

class PutPriceDialog : View.OnClickListener, ChatFragment.SendImageToIssueInvoice {

    override fun imageBitmapData(image: Bitmap) {
        ivImage?.setImageBitmap(image)
    }

    interface PutPriceListener {
        fun onPutPriceInteraction()
    }

    var mListener: PutPriceListener? = null

    internal var context: Context? = null
    private var dialog: Dialog? = null
    private var etPrice: EditText? = null
    private var btnSend: Button? = null
    private var uploadPhoto: FrameLayout? = null
    private var ivImage: ImageView? = null
    var chatFragment :ChatFragment? = null

    fun showDialog(activity: Activity, putPriceListener: PutPriceListener) {
        chatFragment = ChatFragment()
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false);
        dialog?.setContentView(R.layout.layout_put_price)
        mListener = putPriceListener

        etPrice = dialog?.findViewById(R.id.etPrice)
        btnSend = dialog?.findViewById(R.id.btnSend)
        uploadPhoto = dialog?.findViewById(R.id.uploadPhoto)
        ivImage = dialog?.findViewById(R.id.ivImage)

        btnSend?.setOnClickListener(this)
        uploadPhoto?.setOnClickListener(this)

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



    override fun onClick(v: View?) {

        when(v){
            btnSend ->{
                mListener?.onPutPriceInteraction()
            }

            uploadPhoto ->{
                chatFragment?.onPutPriceInteraction()
            }
        }

    }
}