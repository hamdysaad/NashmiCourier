package com.mnasat.nashmi.courier.ui.fragment.nearby_orders

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R

class NearbyOrdersFragment : Fragment() {
    private var listener: OnNearbyOrdersFragmentInteractionListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_nearby_orders, container, false)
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
