package base.shgardi.basestructure.base.views

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.Button
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.R
@SuppressLint("NewApi", "AppCompatCustomView")
//class ButtonConfirm : AppCompatButton {
class ButtonConfirm : Button {


    constructor(context: Context?) :
            super(context) {
        setDefaults()
    }

    constructor(context: Context?, attributeSet: AttributeSet?) :
            super(context, attributeSet) {
        setDefaults()
    }

    constructor(context: Context?, attributeSet: AttributeSet?, difStyle: Int?)
            : super(context, attributeSet) {
        setDefaults()
    }

    private fun setDefaults() {
        //Text config
//        textSize = context.resources.getDimension(R.dimen._10sdp)
        textSize = context.resources.getInteger(R.integer.text_size_midium).toFloat()
        setTextColor(ContextCompat.getColor(context, R.color.black))
//        setTextColor(ContextCompat.getColor(context, R.color.white))
//        typeface = Typeface.DEFAULT_BOLD
//        typeface = Typeface.DEFAULT
        isAllCaps = false

        //Bg config
        background = context.getDrawable(R.drawable.rounded_bg_yellow_orange)
        setPadding(context.resources.getDimension(R.dimen._5sdp).toInt(),
            context.resources.getDimension(R.dimen._5sdp).toInt(),
            context.resources.getDimension(R.dimen._5sdp).toInt(),
            context.resources.getDimension(R.dimen._5sdp).toInt())


        //Setting elevation
        elevation = context.resources.getDimension(R.dimen._5sdp)


    }


}