package com.mnasat.nashmi.courier.ui.compensation.add


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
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

        if (Locale.getDefault().language == "ar")
            ivBackCompensation.rotationY = 180f

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }



    }


}
