package com.mnasat.nashmi.courier.presentation.compensation.addCompensation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.bean.Question
import kotlinx.android.synthetic.main.item_compensation_question.view.*
import java.util.ArrayList

class CompensationQuestionAdapter(private var questions: ArrayList<Question>,
                                  private var mContext: Context,
                                  private var mListener: OnAnswerChangedListener,
                                  private var canEdit: Boolean = true)
    : androidx.recyclerview.widget.RecyclerView.Adapter<CompensationQuestionAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_compensation_question, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val question = questions[position]
        holder.tvQuestion.text = question.text

        holder.rbYes.isChecked = question.answer
        holder.rbNo.isChecked = !question.answer


        if (position == questions.size - 1) {
            holder.view.visibility = View.GONE
        }

        if (!canEdit) {
            holder.rbNo.isEnabled = false
            holder.rbYes.isEnabled = false
        }

        holder.rbYes.setOnClickListener {
            mListener.onAnswerChange(position, question.id, true)
        }

        holder.rbNo.setOnClickListener {
            mListener.onAnswerChange(position, question.id, false)
        }
    }


    override fun getItemCount(): Int {
        return questions.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var tvQuestion: TextView = itemView.tvCompensationQuestion
        var rbYes: RadioButton = itemView.rbAnswerYes
        var rbNo: RadioButton = itemView.rbAnswerNo
        var view: View = itemView.viewItemCompensationQuestion


    }

    interface OnAnswerChangedListener {
        fun onAnswerChange(pos: Int, questionId: Int, answer: Boolean)
    }

}
