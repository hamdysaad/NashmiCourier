package com.mnasat.nashmi.courier.ui.compensation.add

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.model.Question
import kotlinx.android.synthetic.main.item_compensation_question.view.*
import java.util.ArrayList

class CompensationQuestionAdapter(private var questions: ArrayList<Question>,
                                  private var mContext: Context)
    : androidx.recyclerview.widget.RecyclerView.Adapter<CompensationQuestionAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_compensation_question, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val question = questions[position]
        holder.tvQuestion.text = question.text
        holder.rbYes.isChecked = question.isYes
        holder.rbNo.isChecked = question.isYes


        if (position == questions.size - 1) {
            holder.view.visibility = View.GONE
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


}
