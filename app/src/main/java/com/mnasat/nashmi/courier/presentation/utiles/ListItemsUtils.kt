package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.presentation.base.AppBaseRVAdapter

class ListItemsUtils(val context: Context?,
                     private val recyclerView: RecyclerView?,
                     private val swipeRefreshLayout : SwipeRefreshLayout? = null ) {

    var refresh: (() -> Unit)? = null
    set(value) {
        field = value
        swipeRefreshLayout?.isEnabled = true
    }

    var listAdapter: AppBaseRVAdapter<*, *>? = null
        set(value) {
            field = value
            recyclerView?.adapter = field
        }

    init {
        setupList()
    }

    fun setupList() {
        setupRecyclarView()
        swipeRefreshLayout?.setOnRefreshListener { refresh?.invoke() }
        swipeRefreshLayout?.isEnabled = false

    }

    fun setupRecyclarView() {
        recyclerView?.layoutManager = LinearLayoutManager(context)
        recyclerView?.adapter = listAdapter
    }


    fun updateData(data: Resource<List<*>?>?) {
        if (data == null || recyclerView == null) return
        (recyclerView.adapter as AppBaseRVAdapter<*, *>).submitData(data)
        updateRefreshIndicator()
    }

    fun updateRefreshIndicator() {
        swipeRefreshLayout?.isRefreshing = false
    }

}
