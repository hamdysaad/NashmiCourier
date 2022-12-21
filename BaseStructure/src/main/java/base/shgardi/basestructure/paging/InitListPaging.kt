package base.shgardi.basestructure.paging

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.paging.PagingData
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import kotlinx.coroutines.launch


class InitListPaging<T : Any>(val context: Context?,
                       private val recyclerView: RecyclerView?,
                       private val lifecycleOwner: LifecycleOwner,
                       private val swipeRefreshLayout : SwipeRefreshLayout? = null ) {

     var adapter : BasePagedAdapter<T, *>? = null
        set(value) {
            field = value
            getList()?.adapter = initAdapter(field)
        }

    var refresh : (() -> Unit) ? = {refreshAdapter()}


    init {
        getRefresh()?.setOnRefreshListener {
            refresh?.invoke()
        }
    }


    fun getList(): RecyclerView?  = recyclerView

    private fun getRefresh(): SwipeRefreshLayout?  = swipeRefreshLayout


    fun updateData(it: PagingData<T>) {

        lifecycleOwner.lifecycleScope.launch {
            getRefresh()?.isRefreshing = false
            adapter?.submitData(it)
        }
    }


    private fun initAdapter(adapter: BasePagedAdapter<*, *>?): ConcatAdapter {
        return ConcatAdapter(adapter, adapter?.initLoadStateListener())
    }

    fun refreshAdapter() {
        lifecycleOwner.lifecycleScope.launch {
            adapter?.refresh()
        }

    }

 }