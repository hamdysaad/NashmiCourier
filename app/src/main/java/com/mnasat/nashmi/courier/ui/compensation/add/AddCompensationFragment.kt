package com.mnasat.nashmi.courier.ui.compensation.add


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.list.CompensationListAdapter
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.model.CompensationStatus
import com.mnasat.nashmi.courier.ui.compensation.model.OrderItem
import com.mnasat.nashmi.courier.ui.compensation.model.Question
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.CompensationOrdersAdapter
import com.mnasat.nashmi.courier.ui.compensation.ordersDialog.SelectOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import kotlinx.android.synthetic.main.fragment_add_compensation.*
import kotlinx.android.synthetic.main.fragment_compensation_list.*
import kotlinx.android.synthetic.main.layout_compensation_questions.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*


class AddCompensationFragment : BaseFragment() {

    private var layoutManager: LinearLayoutManager? = null
    private var questionsAdapter: CompensationQuestionAdapter? = null
    private var questions = ArrayList<Question>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_compensation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivNewCompensation.visibility = View.GONE

        if (Locale.getDefault().language == "ar") {
            ivBackCompensation.rotationY = 180f
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        }

        ivBackCompensation.setOnClickListener {
            activity!!.onBackPressed()
        }

        tvCompensationTabOther.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            } else {
                tvCompensationTabOther.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            }
        }

        tvCompensationTabDeliveryFee.setOnClickListener {
            invalidateTabs()
            tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.yellow_orange))

        }

        tvCompensationTabOrderAmount.setOnClickListener {
            invalidateTabs()
            tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.white))
            if (Locale.getDefault().language == "ar") {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_left)
            } else {
                tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_yellow_bg_right)
            }
        }


        LinearSelectCompensationOrderNumber.setOnClickListener {
            SelectOrderDialog().showDialog(activity!!, object : SelectOrderDialog.SelectOrderNumberListener{
                override fun onSelectOrderNumber() {

                }

            })
        }

        initQuestionsAdapter()

    }

    private fun initQuestionsAdapter() {
        questions.clear()
        questions.add(Question())
        questions.add(Question())
        questions.add(Question())

        layoutManager = LinearLayoutManager(activity)
        questionsAdapter = CompensationQuestionAdapter(questions,context!!)
        rvCompensationQuestionsList.layoutManager = layoutManager
        rvCompensationQuestionsList.setHasFixedSize(true)
        rvCompensationQuestionsList.adapter = questionsAdapter
    }

    private fun invalidateTabs() {
        tvCompensationTabOther.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabDeliveryFee.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))
        tvCompensationTabOrderAmount.setTextColor(ContextCompat.getColor(context!!, R.color.dimgray))

        tvCompensationTabDeliveryFee.setBackgroundColor(ContextCompat.getColor(context!!, R.color.white))

        if (Locale.getDefault().language == "ar") {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_left)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_right)
        } else {
            tvCompensationTabOrderAmount.setBackgroundResource(R.drawable.curved_white_bg_right)
            tvCompensationTabOther.setBackgroundResource(R.drawable.curved_white_bg_left)
        }
    }


}
