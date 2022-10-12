package com.mnasat.nashmi.courier.presentation.faq


import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentFaqBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_faq.*

@AndroidEntryPoint
class FaqFragment : CourierBaseBackFragment<FragmentFaqBinding>() {

    private var adapter: FaqExpandableAdapter? = null
    val faqViewModel by viewModels<FaqViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // val faqViewModel = ViewModelProviders.of(this).get(FaqViewModel::class.java)
        rv_faq.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
        rv_faq.visibility = View.GONE


        if (NetworkingUtils.isNetworkConnected)
            faqViewModel.faqData()
        else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()

        faqViewModel.faqListLivedata.observe(viewLifecycleOwner) {
            faqProgressbar.visibility = View.GONE
            adapter = FaqExpandableAdapter(it)

            rv_faq.adapter = adapter
            rv_faq.visibility = View.VISIBLE
        }
    }

    override val title: String?
        get() = getString(R.string.questions_and_answers)
    override val layoutRes: Int
        get() = R.layout.fragment_faq

    override fun initUI(savedInstanceState: Bundle?) {}


}
