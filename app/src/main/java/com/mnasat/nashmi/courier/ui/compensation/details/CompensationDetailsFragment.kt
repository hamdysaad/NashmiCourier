package com.mnasat.nashmi.courier.ui.compensation.details


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*


class CompensationDetailsFragment : BaseFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_compensation_details, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivNewCompensation.visibility = View.GONE

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
        }

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }
    }

}
