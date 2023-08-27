package shgardi.finance.wallet.presentation.dialogs

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.recyclerview.widget.RecyclerView
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.ItemWithdrawServicesDialogBinding

class WithdrawAvailableServicesAdapter(
    private val list: List<ClaimResponse>,
    private var onItemClick: ((Int) -> Unit)? = null
    //private val mListener: WithDrawAvailableListener,
) : RecyclerView.Adapter<WithdrawAvailableServicesAdapter.VH>() {


    private var lastButtonSelected: CompoundButton? = null

    class VH(val binding: ItemWithdrawServicesDialogBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemWithdrawServicesDialogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    )


    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: VH, position: Int) {
        val similarList = list[position]
        val  radioButtonNcb = holder.binding.radioButtonNcb
        val  clNcb = holder.binding.clNcb
        holder.binding.dto = similarList

        clNcb.setOnClickListener {
            radioButtonNcb.isChecked = true
        }

        radioButtonNcb.setOnCheckedChangeListener { compoundButton, b ->
            similarList.isSelected = b
            if(b){
                lastButtonSelected?.isChecked = false
                onItemClick?.invoke(position)
                lastButtonSelected = compoundButton
            }
        }

        radioButtonNcb.isChecked = similarList.isSelected
    }

    override fun getItemCount(): Int {
        return list.size
    }
}