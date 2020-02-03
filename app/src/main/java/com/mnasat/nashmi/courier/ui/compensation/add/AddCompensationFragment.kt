package com.mnasat.nashmi.courier.ui.compensation.add


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.SelectOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*


class AddCompensationFragment : BaseFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_compensation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivNewCompensation.visibility = View.GONE

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        }

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }

        tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            } else {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            }
        }

        tvCompensationTabDeliveryFee.setOnClickListener {
            invalidateTabs()
            tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))

        }

        tvCompensationTabOrderAmount.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            } else {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            }
        }


        LinearSelectCompensationOrderNumber.setOnClickListener {
            SelectOrderDialog().showDialog(activity!!, object : SelectOrderDialog.SelectOrderNumberListener{
                override fun onSelectOrderNumber() {

                }

            })
        }

    }

    private fun invalidateTabs() {
        tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))

        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.white))

        if (Locale.getDefault().language == "ar") {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        } else {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_right)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_left)
        }
    }


}
