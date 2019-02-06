package com.mnasat.nashmi.courier.ui.fragment.home

import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.Store


class HomeFragment : Fragment() {
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var adapter: RecyclerView.Adapter<StoresListAdapter.ViewHolder>? = null
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        //init UI
        val rootView = inflater.inflate(R.layout.fragment_home, container, false)
        recyclerView = rootView.findViewById(R.id.recycler_view_rests) as RecyclerView
        layoutManager = LinearLayoutManager(activity)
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




