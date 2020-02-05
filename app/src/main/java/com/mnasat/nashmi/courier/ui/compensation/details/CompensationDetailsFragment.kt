package com.mnasat.nashmi.courier.ui.compensation.details


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.activity.CompensationActivity
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.list.CompensationListViewModel
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.utilis.ARG_COMPENSATION_ID
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.fragment_compensation_details.*
import kotlinx.android.synthetic.main.layout_compensation_attached_notes.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*


class CompensationDetailsFragment : BaseFragment() {
    val model by viewModels<CompensationDetailsViewModel>()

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

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as CompensationActivity).navController!!.popBackStack()
            (activity as CompensationActivity).navController!!.navigate(R.id.compensationListFragment)

        })

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }

        getDetails()

    }

    private fun getDetails() {
        val id = getPassedCompensationID()
        model.getCompensationDetails(id)
        model.compensationLiveData.observe(this, androidx.lifecycle.Observer { compensationItem ->
            updateUI(compensationItem)
        })
    }

    private fun getPassedCompensationID(): String {
        return try {
            arguments!!.getString(ARG_COMPENSATION_ID)!!
        } catch (e: Exception) {
            ""
        }
    }

    private fun updateUI(compensation: CompensationItem) {

        tvNumberCompensationDetails.text = getString(R.string.compensation_no)
                .plus(" ").plus(compensation.compensationNumber)

        tvOrderNumberCompensationDetails.text = getString(R.string.order_number)
                .plus(" ").plus(compensation.orderNumber)

        etNoteCompensationDetails.text = compensation.notes


    }

}
