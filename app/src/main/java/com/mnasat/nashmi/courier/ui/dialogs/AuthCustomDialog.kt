package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.InputType
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.*
import androidx.constraintlayout.widget.Group
import com.appizona.yehiahd.fastsave.FastSave
import com.jakewharton.rxbinding.widget.RxTextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.utilis.*
import pl.droidsonroids.gif.GifDrawable
import pl.droidsonroids.gif.GifImageView
import rx.android.schedulers.AndroidSchedulers
import java.util.concurrent.TimeUnit

/**
 * Created by Shehab on 12/04/2019.
 */

class AuthCustomDialog{


    var dialog: Dialog? = null
    var context: Context? = null
    var ivGif : GifImageView? = null

    fun showDialog(activity: Activity,type: Int) {
        dialog = Dialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.custom_dialog_auth)
        dialog?.setCancelable(true)

        ivGif = dialog?.findViewById(R.id.ivGif)

        checkDialogType(type)


        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()
    }

    fun dismissDialog(){
        dialog?.dismiss()
    }


    private fun checkDialogType(type: Int){
        when(type){
            CHANGE_PASSWORD ->{
//                val gifFromResource = GifDrawable(context!!.resources, R.drawable.ic_change_password_gif)

                ivGif?.setImageResource(R.drawable.ic_change_password_gif)
            }
            LOG_IN ->{

            }
            CHANGE_PHONE_NUMBER ->{

            }
            CANT_CHANGE_PHONE_NUMBER ->{

            }
            ACCOUNTED_CREATED ->{

            }
        }
    }

}
