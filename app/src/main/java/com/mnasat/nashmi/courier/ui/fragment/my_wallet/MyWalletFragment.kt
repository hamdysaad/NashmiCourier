package com.mnasat.nashmi.courier.ui.fragment.my_wallet


import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.MyWalletRecyclerAdapter
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_my_wallet.*


class MyWalletFragment : Fragment(), MyWalletRecyclerAdapter.OnItemClickListener {
    override fun onClick(pos: Int) {

    }

    private var layoutManager: RecyclerView.LayoutManager? = null
    private var myWalletAdapter: MyWalletRecyclerAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_my_wallet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        layoutManager = LinearLayoutManager(activity)
        myWalletAdapter = MyWalletRecyclerAdapter(activity!!,this)
        rvMyWallet.layoutManager = layoutManager
        rvMyWallet.setHasFixedSize(true)
        rvMyWallet.adapter = myWalletAdapter
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.my_wallet))
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }
}
