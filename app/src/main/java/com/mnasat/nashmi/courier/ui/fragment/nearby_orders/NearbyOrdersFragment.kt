package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.fragment_nearby_orders.*

const val NEARBY = 1
const val HIGHEST_PRICE = 2

class NearbyOrdersFragment : Fragment(), View.OnClickListener {

    private var listener: OnNearbyOrdersFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_nearby_orders, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        tvNearby.setOnClickListener(this)
        tvHighestPrice.setOnClickListener(this)
    }



    override fun onClick(v: View?) {
        when (v) {
            tvNearby -> {
                setTapsBackground(tvNearby,tvHighestPrice,NEARBY,activity!!)
            }
            tvHighestPrice -> {
                setTapsBackground(tvHighestPrice,tvNearby,HIGHEST_PRICE,activity!!)

            }
        }
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnNearbyOrdersFragmentInteractionListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    interface OnNearbyOrdersFragmentInteractionListener {
        fun onNearbyOrdersFragmentInteraction()
    }

}
