package base.shgardi.basestructure.base.authentication.login.dialog

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.CallSuper
import androidx.constraintlayout.widget.ConstraintLayout
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.utils.handleWindowSize
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog


class SelectCountryCodeDialog {

    var dialog: BottomSheetDialog? = null
    var context: Context? = null
    var clEG: ConstraintLayout? = null
    var clKsa: ConstraintLayout? = null
    var ivClose: ImageView? = null
    var icSelectedKsa: ImageView? = null
    var icSelectedEg: ImageView? = null

     var bottomSheetBehavior: BottomSheetBehavior<FrameLayout?>? = null
     var bottomSheet: FrameLayout? = null

    private lateinit var mListener: CountryCodeListener

    fun showDialog(context: AppBaseActivity<*>, listener: CountryCodeListener, selectedCountryCode: String?) {
        if(dialog?.isShowing == true) return
        dialog = BottomSheetDialog(context)
        this.context = context
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.select_country_code_dialog)
        dialog?.setCancelable(true)

        mListener = listener

        clEG = dialog?.findViewById(R.id.cl_select_egypt)
        clKsa = dialog?.findViewById(R.id.cl_select_ksa)
        ivClose = dialog?.findViewById(R.id.ic_close_dialog)
        icSelectedEg = dialog?.findViewById(R.id.ic_selected_eg)
        icSelectedKsa = dialog?.findViewById(R.id.ic_selected_ksa)

        val applicationContext = context.applicationContext

        if(applicationContext is App){
            if(applicationContext.getIsDebugBuild().not() && applicationContext.getBuildType() == FlavorType.PROD )
                clEG?.visibility = View.GONE
            else
                clEG?.visibility = View.VISIBLE
        }

        if (selectedCountryCode == COUNTRY_CODE_EGYPT)
            icSelectedEg?.visibility = View.VISIBLE else icSelectedKsa?.visibility = View.VISIBLE

        dialog?.setOnShowListener {
            onShowListener(it)
        }

        ivClose?.setOnClickListener {
            dialog?.dismiss()
        }

        clKsa?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseKSA()
        }

        clEG?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseEG()
        }

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.handleWindowSize()

        dialog?.show()
    }

    fun showDialogFragment(context: Context, listener: CountryCodeListener, selectedCountryCode: String?) {
        if(dialog?.isShowing == true) return
        dialog = BottomSheetDialog(context)
        this.context = context
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.select_country_code_dialog)
        dialog?.setCancelable(true)

        mListener = listener

        clEG = dialog?.findViewById(R.id.cl_select_egypt)
        clKsa = dialog?.findViewById(R.id.cl_select_ksa)
        ivClose = dialog?.findViewById(R.id.ic_close_dialog)
        icSelectedEg = dialog?.findViewById(R.id.ic_selected_eg)
        icSelectedKsa = dialog?.findViewById(R.id.ic_selected_ksa)

        val applicationContext = context.applicationContext

        if(applicationContext is App){
            if(applicationContext.getIsDebugBuild().not() && applicationContext.getBuildType() == FlavorType.PROD )
                clEG?.visibility = View.GONE
            else
                clEG?.visibility = View.VISIBLE
        }

        if (selectedCountryCode == COUNTRY_CODE_EGYPT)
            icSelectedEg?.visibility = View.VISIBLE else icSelectedKsa?.visibility = View.VISIBLE

        dialog?.setOnShowListener {
            onShowListener(it)
        }

        ivClose?.setOnClickListener {
            dialog?.dismiss()
        }

        clKsa?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseKSA()
        }

        clEG?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseEG()
        }

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.handleWindowSize()

        dialog?.show()
    }

    @CallSuper
     open fun onShowListener(it: DialogInterface?) {
        val d = it as BottomSheetDialog
        bottomSheet = d.findViewById<View>(R.id.design_bottom_sheet) as FrameLayout?
        bottomSheetBehavior = bottomSheet?.let { BottomSheetBehavior.from(it)  }
        it.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        bottomSheetBehavior?.isDraggable = false
        bottomSheetBehavior?.isHideable = false

        bottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }
    interface CountryCodeListener {
        fun onChooseKSA()
        fun onChooseEG()
    }
}