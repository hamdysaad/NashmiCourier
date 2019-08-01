package com.mnasat.nashmi.courier.ui.fragment.faq


import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.FaqExpandableAdapter
import com.mnasat.nashmi.courier.model.faq.Question
import com.mnasat.nashmi.courier.model.faq.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlinx.android.synthetic.main.custom_toolbar.*
import kotlinx.android.synthetic.main.fragment_faq.*
import java.util.*


class FaqFragment : androidx.fragment.app.Fragment(), View.OnClickListener {

    interface OnFaqFragmentInteract {
        fun onFaqFragmentInteract()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ib_menu_main_fragment -> {
                mListener?.onFaqFragmentInteract()
            }
        }
    }

    private var mListener: OnFaqFragmentInteract? = null
    private var adapter: FaqExpandableAdapter? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_faq, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val model = ViewModelProviders.of(this).get(FaqViewModel::class.java)
        rv_faq.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        rv_faq.visibility = View.GONE

        if (Locale.getDefault().language == "ar")
            ib_menu_main_fragment.rotationY = 180f

        if (NetworkingUtils.isNetworkConnected)
            model.faqData(activity)
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        model.data.observe(this, Observer<List<Response>> {

            faqProgressbar.visibility = View.GONE
            val dummy = ArrayList<Response>()
            for (i in 0 until it!!.size) {
                val question: Question = it[i].question
                val questionList = ArrayList<Question>()
                questionList.add(question)
                val response = Response(it[i].question.title, questionList)
                dummy.add(response)
            }

            adapter = FaqExpandableAdapter(this.context, dummy)
            rv_faq.adapter = adapter
            rv_faq.visibility = View.VISIBLE
        })

        ibNotification.visibility = View.GONE
        tvCustomToolbarText.text = getString(R.string.faq)
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(activity!!, R.drawable.ic_back))
        ib_menu_main_fragment.setOnClickListener(this)
    }

    override fun onResume() {
        super.onResume()
        if (isAdded) {
            (activity as MainActivity).showOrHideToolbar(false)
            (activity as MainActivity).showOrHideNotificationButton(false)
        }
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).showOrHideToolbar(true)
        (activity as MainActivity).showOrHideNotificationButton(true)
    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnFaqFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity.toString() + " must implement OnHeadlineSelectedListener")
        }
    }

}
