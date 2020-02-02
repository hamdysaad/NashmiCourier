package com.mnasat.nashmi.courier.ui.compensation.list


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_support_chat_sessions.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import kotlinx.android.synthetic.main.layout_no_compensation.*
import java.util.*


class CompensationListFragment : BaseFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_compensation_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (Locale.getDefault().language == "ar")
            ivBackCompensation.rotationY = 180f

        ivNewCompensation.setOnClickListener {
            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        }

        btnAddCompensation.setOnClickListener {
            (activity as CompensationActivity).navController!!.navigate(R.id.addCompensationFragment)
        }

        ivBackCompensation.setOnClickListener {
            activity!!.finish()
        }


    }

}
