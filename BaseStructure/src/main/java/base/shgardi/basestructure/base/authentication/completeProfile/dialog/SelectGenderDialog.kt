package base.shgardi.basestructure.base.authentication.completeProfile.dialog

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import base.shgardi.basestructure.app_base.GENDER_FEMALE
import base.shgardi.basestructure.app_base.GENDER_MALE
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.handleWindowSize
import com.google.android.material.bottomsheet.BottomSheetDialog


object SelectGenderDialog {

    var dialog: BottomSheetDialog? = null
    var context: Context? = null
    var clMale: ConstraintLayout? = null
    var clFemale: ConstraintLayout? = null
    var ivClose: ImageView? = null
    var icMaleSelected: ImageView? = null
    var icFemaleSelected: ImageView? = null

    private lateinit var mListener: GenderSelectionListener

    fun showDialog(context: Context, listener: GenderSelectionListener, maleSelected: String?) {
        dialog = BottomSheetDialog(context)
        this.context = context
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.select_gender_dialog)
        dialog?.setCancelable(true)

        mListener = listener

        clMale = dialog?.findViewById(R.id.cl_select_male)
        clFemale = dialog?.findViewById(R.id.cl_select_female)
        ivClose = dialog?.findViewById(R.id.ic_close_dialog)
        icMaleSelected = dialog?.findViewById(R.id.ic_selected_male)
        icFemaleSelected = dialog?.findViewById(R.id.ic_selected_female)

        if (maleSelected != null) {
            icMaleSelected?.isVisible = maleSelected == GENDER_MALE
            icFemaleSelected?.isVisible = maleSelected == GENDER_FEMALE
        }

        ivClose?.setOnClickListener {
            dialog?.dismiss()
        }

        clMale?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseMale()
        }

        clFemale?.setOnClickListener {
            dialog?.dismiss()
            listener.onChooseFemale()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.handleWindowSize()
        dialog?.show()
    }


    interface GenderSelectionListener {
        fun onChooseMale()
        fun onChooseFemale()
    }
}