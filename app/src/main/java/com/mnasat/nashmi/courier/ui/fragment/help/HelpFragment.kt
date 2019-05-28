package com.mnasat.nashmi.courier.ui.fragment.help

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity

class HelpFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_help, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.complains_suggestions))
    }
}
