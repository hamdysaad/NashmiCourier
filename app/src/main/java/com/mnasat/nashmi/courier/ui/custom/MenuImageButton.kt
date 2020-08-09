package com.mnasat.nashmi.courier.ui.custom

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.ImageButton
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.ENGLISH_US
import com.mnasat.nashmi.courier.utilis.getAppLanguage

@SuppressLint("AppCompatCustomView")
class MenuImageButton @JvmOverloads constructor(
        context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ImageButton(context, attrs, defStyleAttr) {

    init {
        initImageIcon()
    }


    private fun initImageIcon() {
        this.setImageResource(R.drawable.side_menu_orange_en)

        if (getAppLanguage() == ENGLISH_US) {
            rotationY = -180f
        }
    }
}