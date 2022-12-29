package base.shgardi.basestructure.data_layer.wrappers.contextwrapper

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo

class ShgardiContextWrapperImpl(
    private val context: Context
) : ShgardiContextWrapper {

    override fun isInternetConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork: NetworkInfo? = cm.activeNetworkInfo
        return activeNetwork?.isConnected == true
    }
}