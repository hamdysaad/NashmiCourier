package com.mnasat.nashmi.courier.ui.fragment
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R


open class BaseFragment : Fragment() {

    open fun onBackPressed():Boolean {
        return false
    }


}
