package com.mnasat.nashmi.courier.presentation.compensation

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogCompensationPolicyBinding
import com.mnasat.nashmi.courier.presentation.compensation.addCompensation.AddCompensationViewModel
import com.mnasat.nashmi.courier.presentation.models.Policy

class CompensationPolicyDialog {

    var dialog: Dialog? = null
    var ownerFragment: Fragment? = null
    private var adapter: CompensationPolicyAdapter? = null
    private var policies = ArrayList<Policy>()

    private lateinit var binding: DialogCompensationPolicyBinding

    fun showDialog(fragment: Fragment, model: AddCompensationViewModel) {
        dialog = Dialog(fragment.requireContext())
        binding = DialogCompensationPolicyBinding.inflate(
            LayoutInflater.from(fragment.requireContext()), null, false
        )
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(binding.root)
        ownerFragment = fragment


        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)
        dialog?.show()

        binding.btnOkCompensationPolicy.setOnClickListener {
            dialog!!.dismiss()
        }

        policies.clear()
        val layoutManager = LinearLayoutManager(fragment.requireContext())
        adapter = CompensationPolicyAdapter(policies)
        binding.rvCompensationPolicies.layoutManager = layoutManager
        binding.rvCompensationPolicies.setHasFixedSize(true)
        binding.rvCompensationPolicies.adapter = adapter

        getPolicies(model)

    }

    private fun getPolicies(model: AddCompensationViewModel) {
        model.getCompensationPolicies()
        model.policiesLiveData.observe(ownerFragment!!.viewLifecycleOwner, Observer {
            policies.addAll(it!!)
            adapter!!.notifyDataSetChanged()
        })

    }

}


