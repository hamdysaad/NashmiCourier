package com.mnasat.nashmi.courier.presentation.faq


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.Question
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import kotlinx.android.synthetic.main.fragment_faq.*
import java.util.*


class FaqFragment : androidx.fragment.app.Fragment() {

    private var adapter: FaqExpandableAdapter? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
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
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()
        model.data.observe(viewLifecycleOwner, Observer<List<FaqResponse>> {

            faqProgressbar.visibility = View.GONE
            val dummy = ArrayList<FaqResponse>()
            for (i in it!!.indices) {
                val question: Question? = it[i].question
                val questionList = ArrayList<Question?>()
                questionList.add(question)
                val response = FaqResponse(it[i].question?.title, questionList)
                dummy.add(response)
            }


            adapter = FaqExpandableAdapter(
                dummy
            )
            rv_faq.adapter = adapter
            rv_faq.visibility = View.VISIBLE
        })
    }


}
