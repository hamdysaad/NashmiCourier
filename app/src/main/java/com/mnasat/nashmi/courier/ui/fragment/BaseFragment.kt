package com.mnasat.nashmi.courier.ui.fragment
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.mnasat.nashmi.courier.R


open class BaseFragment : androidx.fragment.app.Fragment() {

    open fun onBackPressed():Boolean {
        return false
    }


}
