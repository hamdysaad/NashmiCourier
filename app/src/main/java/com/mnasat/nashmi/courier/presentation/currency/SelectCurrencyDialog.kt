package com.mnasat.nashmi.courier.presentation.currency

import android.app.Application
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogSelectCurrencyBinding
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import timber.log.Timber

class SelectCurrencyDialog : CurrencyAdapter.OnItemClickListener {

    interface SelectCurrencyListener {
        fun onSelectCurrency(currency: CurrenciesResponse, pos: Int)
    }

    var mListener: SelectCurrencyListener? = null
    private var layoutManager: LinearLayoutManager? = null
    private var ordersNumberAdapter: CurrencyAdapter? = null
    private var currencies = ArrayList<CurrenciesResponse>()
    var context: Context? = null
    var application: Application? = null

    //    var ownerFragment: Fragment? = null
    var dialog: Dialog? = null


    fun showDialog(
        context: Context,
        currencyList: ArrayList<CurrenciesResponse>,
        listener: SelectCurrencyListener,
        selectedItemInAdapter: String
    ) {

        val binding = DialogSelectCurrencyBinding.inflate(
            LayoutInflater.from(context), null, false
        )

        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setContentView(binding.root)
        mListener = listener
        this.currencies = currencyList
        this.context = context
//        ownerFragment = fragment

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()


        layoutManager = LinearLayoutManager(context)
        ordersNumberAdapter = CurrencyAdapter(currencies, context, this, selectedItemInAdapter)
        binding.rvSelectCurrency.layoutManager = layoutManager
        binding.rvSelectCurrency.adapter = ordersNumberAdapter
    }


    override fun onItemClick(pos: Int) {
        if (currencies.isNotEmpty()) {
            val currencyItem = currencies[pos]
            mListener!!.onSelectCurrency(currencyItem, pos)
            Timber.d("SelectedPosition in dialog $pos")
            dialog!!.dismiss()
        }

    }


}


