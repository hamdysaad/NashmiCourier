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
import androidx.navigation.fragment.findNavController
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.FaqExpandableAdapter
import com.mnasat.nashmi.courier.model.faq.Question
import com.mnasat.nashmi.courier.model.faq.Response
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import kotlinx.android.synthetic.main.fragment_faq.*
import kotlinx.android.synthetic.main.main_toolbar.*
import java.util.*


class FaqFragment : androidx.fragment.app.Fragment() {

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
    }


}
