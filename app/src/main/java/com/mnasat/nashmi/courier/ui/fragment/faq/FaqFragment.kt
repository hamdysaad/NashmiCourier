package com.mnasat.nashmi.courier.ui.fragment.faq


import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.FaqExpandableAdapter
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.Question
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.faq.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import kotlinx.android.synthetic.main.fragment_faq.*


import java.util.ArrayList


class FaqFragment : Fragment() {
    private var adapter: FaqExpandableAdapter? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_faq, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val model = ViewModelProviders.of(this).get(FaqViewModel::class.java)
        rv_faq.layoutManager = LinearLayoutManager(activity)
        rv_faq.visibility = View.GONE
        model.faqData(activity)
        model.data.observe(this, Observer<List<Response>> {

            faqProgressbar.visibility = View.GONE
            val dummy = ArrayList<Response>()
            for (i in 0 until it!!.size){
                val question : Question = it[i].question
                val questionList = ArrayList<Question>()
                questionList.add(question)
                val response = Response(it[i].question.title , questionList)
                dummy.add(response)
            }

            adapter = FaqExpandableAdapter(this.context,dummy)
            rv_faq.adapter = adapter
            rv_faq.visibility = View.VISIBLE
        })
    }


    override fun onResume() {
        super.onResume()
        if (isAdded) {
            (activity as MainActivity).setMarginBetweenToolbarAndFrag()
            (activity as MainActivity).setToolbarTitle(getString(R.string.faq))
            (activity as MainActivity).showOrHideNotificationButton(false)
        }
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }


}
