package com.mnasat.nashmi.courier.presentation.compensation

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.AddCompensationViewModel
import com.mnasat.nashmi.courier.presentation.models.Policy
import kotlinx.android.synthetic.main.dialog_compensation_policy.*

class CompensationPolicyDialog {


    var mContext: Context? = null
    var dialog: Dialog? = null
    var ownerFragment: Fragment? = null
    private var layoutManager: LinearLayoutManager? = null
    private var adapter: CompensationPolicyAdapter? = null
    private var policies = ArrayList<Policy>()

    fun showDialog(fragment: Fragment, model: AddCompensationViewModel) {
        dialog = Dialog(fragment.requireContext())
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_compensation_policy)
        mContext = fragment.requireContext()
        ownerFragment = fragment


        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)
        dialog?.show()

        dialog!!.btnOkCompensationPolicy.setOnClickListener {
            dialog!!.dismiss()
        }

        initAdapter()

        getPolicies(model)

    }

    private fun getPolicies(model: AddCompensationViewModel) {
        model.getCompensationPolicies()
        model.policiesLiveData.observe(ownerFragment!!.viewLifecycleOwner, Observer {
            policies.addAll(it!!)
            adapter!!.notifyDataSetChanged()
        })

    }


    private fun initAdapter() {
        policies.clear()
        layoutManager = LinearLayoutManager(mContext!!)
        adapter = CompensationPolicyAdapter(policies)
        dialog!!.rvCompensationPolicies.layoutManager = layoutManager
        dialog!!.rvCompensationPolicies.setHasFixedSize(true)
        dialog!!.rvCompensationPolicies.adapter = adapter
    }

}


