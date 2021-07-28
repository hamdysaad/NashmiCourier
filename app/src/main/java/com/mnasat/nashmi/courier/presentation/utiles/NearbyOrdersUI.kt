package com.mnasat.nashmi.courier.ui.multiple.other

import android.content.Context
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.HIGHEST_PRICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter.NEARBY


fun setTapsBackground(activeView: TextView, dimmedView: TextView,type: Int ,activity: Context) {
    setActiveAndDimmedViewBackgroundDrawable(activeView, dimmedView, type, activity)
    setActiveAndDimmedViewsTextColor(activeView, dimmedView, activity)
}

fun setActiveAndDimmedViewsTextColor(activeView: TextView, dimmedView: TextView, activity: Context) {
    activeView.setTextColor(ContextCompat.getColor(activity, R.color.white))
    dimmedView.setTextColor(ContextCompat.getColor(activity, R.color.outer_space))
}

fun setActiveAndDimmedViewBackgroundDrawable(activeView: TextView, dimmedView: TextView, type: Int,activity: Context) {
    when (type) {
        NEARBY -> {
            activeView.background = ContextCompat.getDrawable(activity, R.drawable.left_cornered_orange)
            dimmedView.background = ContextCompat.getDrawable(activity, R.drawable.right_cornered_gray)
        }
        HIGHEST_PRICE -> {
            activeView.background = ContextCompat.getDrawable(activity, R.drawable.right_cornered_orange)
            dimmedView.background = ContextCompat.getDrawable(activity, R.drawable.left_cornered_gray)
        }
    }
}