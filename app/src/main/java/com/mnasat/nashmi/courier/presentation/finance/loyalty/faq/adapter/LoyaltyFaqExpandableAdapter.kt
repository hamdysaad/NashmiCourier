package shgardi.finance.loyalty.presentation.faq.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.faq.FAQModel
import com.mnasat.nashmi.courier.presentation.finance.loyalty.faq.adapter.LoyaltyFaqGroupViewHolder

class LoyaltyFaqExpandableAdapter(val context: Context?, private val groups: List<FAQModel?>?) :
    RecyclerView.Adapter<LoyaltyFaqGroupViewHolder>() {

    var mExpandedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LoyaltyFaqGroupViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.loyality_faq_parent, parent, false)
        return LoyaltyFaqGroupViewHolder(view, context)

    }

    override fun onBindViewHolder(holder: LoyaltyFaqGroupViewHolder, position: Int) {
        val question = groups?.get(position)
        holder.setTitle(question!!)
        val isExpanded = position == mExpandedPosition
        holder.answers.visibility = if (isExpanded) View.VISIBLE else View.GONE
        holder.itemView.isActivated = isExpanded


        if (holder.itemView.isActivated)
            holder.itemView.background = AppCompatResources.getDrawable(context!!,R.drawable.fag_selected_parent_bg)
        else
            holder.itemView.background = AppCompatResources.getDrawable(context!!,R.drawable.fag_parent_bg)


        holder.itemView.setOnClickListener {
            mExpandedPosition = if (isExpanded) -1 else position
            notifyDataSetChanged()
        }

    }

    override fun getItemCount(): Int {
        return groups?.size ?: 0
    }
}