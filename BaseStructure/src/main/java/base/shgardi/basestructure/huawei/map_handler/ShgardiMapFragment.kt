package base.shgardi.basestructure.huawei.map_handler

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.R
import base.shgardi.basestructure.utils.HmsGmsUtil

class ShgardiMapFragment() : Fragment() {


    var iShgardiMapSupportFragment: IShgardiMapSupportFragment? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(layoutRes, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        iShgardiMapSupportFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMap) as? IShgardiMapSupportFragment

    }

    fun getMapAsync(onMapReadyCallback: ShgardiOnMapReadyCallback) {

        iShgardiMapSupportFragment?.getShgardiMapAsync(onMapReadyCallback)

    }


    val layoutRes: Int
        get() = if (HmsGmsUtil.isGmsAvailable(context)) R.layout.fragment_gms_map else R.layout.fragment_hms_map


}