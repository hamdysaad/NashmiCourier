package com.mnasat.nashmi.courier.ui.compensation.policyDialog

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.add.AddCompensationViewModel
import com.mnasat.nashmi.courier.ui.compensation.bean.Policy
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.CompensationOrdersAdapter
import kotlinx.android.synthetic.main.dialog_compensation_order_number.*
import kotlinx.android.synthetic.main.dialog_compensation_policy.*
import java.util.ArrayList

class CompensationPolicyDialog {


    var mContext: Activity? = null
    var dialog: Dialog? = null
    var ownerFragment: Fragment? = null
    private var layoutManager: LinearLayoutManager? = null
    private var adapter: CompensationPolicyAdapter? = null
    private var policies = ArrayList<Policy>()

    fun showDialog(fragment: Fragment, activity: Activity) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(R.layout.dialog_compensation_policy)
        mContext = activity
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

        getPolicies()

    }

    private fun getPolicies() {
        val model = AddCompensationViewModel()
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


