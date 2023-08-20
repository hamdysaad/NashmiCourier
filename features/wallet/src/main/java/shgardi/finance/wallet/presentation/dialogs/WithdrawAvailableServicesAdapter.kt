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


    private var checkedRadioButton: CompoundButton? = null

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

        holder.binding.apply {
            dto = similarList

            clNcb.setOnClickListener {
                radioButtonNcb.isChecked = true
                onItemClick?.invoke(position)
            }

            radioButtonNcb.setOnCheckedChangeListener(checkedChangeListener)
            if (radioButtonNcb.isChecked) {
                checkedRadioButton = radioButtonNcb
            }

        }
    }

    private val checkedChangeListener =
        CompoundButton.OnCheckedChangeListener { compoundButton, isChecked ->
            checkedRadioButton?.apply { setChecked(!isChecked) }
            checkedRadioButton = compoundButton.apply { setChecked(isChecked) }
        }

    override fun getItemCount(): Int {
        return list.size
    }
}