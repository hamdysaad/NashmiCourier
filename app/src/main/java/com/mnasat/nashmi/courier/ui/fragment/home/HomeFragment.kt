package com.mnasat.nashmi.courier.ui.fragment.home

import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Store


class HomeFragment : androidx.fragment.app.Fragment() {
    private var layoutManager: androidx.recyclerview.widget.RecyclerView.LayoutManager? = null
    private var adapter: androidx.recyclerview.widget.RecyclerView.Adapter<StoresListAdapter.ViewHolder>? = null
    private lateinit var recyclerView: androidx.recyclerview.widget.RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        //init UI
        val rootView = inflater.inflate(R.layout.fragment_home, container, false)
        recyclerView = rootView.findViewById(R.id.recycler_view_rests) as androidx.recyclerview.widget.RecyclerView
        layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        recyclerView.layoutManager = layoutManager


        //init ModelView
        val model: HomeViewModel = ViewModelProviders.of(this).get(HomeViewModel::class.java)
        model.loadNearestStores()

        //display message from API
        model.message.observe(this, Observer<String> {
            Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
        })


        //set adapter
        model.stores.observe(this, Observer<List<Store>> {
            adapter = StoresListAdapter(it!!, this.context!!)
            recyclerView.adapter = adapter
            (adapter as StoresListAdapter).notifyDataSetChanged()
        })

        return rootView

    }

    override fun onResume() {
        activity!!.title = getString(R.string.app_name)
        super.onResume()
    }


}




