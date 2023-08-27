package shgardi.finance.wallet.presentation.dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.shgardi.basecore.presentation.extensions.showErrorMsgDialog
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.WithdrawServicesDialogBinding
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType
import shgardi.finance.wallet.presentation.withdraw.bankaccount.WithDrawActivity

class WithDrawAvailableServicesDialog: BottomSheetDialogFragment() {

    private var walletValue: Double = 0.0
    private var availableClaimList: List<ClaimResponse> = emptyList()
    private var userSelectedClaimType: ClaimResponse? = null


    private lateinit var binding: WithdrawServicesDialogBinding
    lateinit var adapter: WithdrawAvailableServicesAdapter

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = WithdrawServicesDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(context).setView(binding.root)
        val dialog = builder.create()
        dialog.window?.decorView?.setBackgroundResource(R.drawable.white_cornered_bg_10dp)
        dialog.window?.setGravity(Gravity.BOTTOM)
        dialog.setCancelable(true)
        dialog.setCanceledOnTouchOutside(true)

        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter(availableClaimList)
        initConfirmBtn()


    }

    private fun initAdapter(list: List<ClaimResponse>){
        val linearLayoutManager = LinearLayoutManager(context)
        binding.rvWithdraw.layoutManager = linearLayoutManager
        list.firstOrNull()?.isSelected = true
        adapter = WithdrawAvailableServicesAdapter(list){
            userSelectedClaimType = list[it]
        }
        binding.rvWithdraw.adapter = adapter

    }

    private fun initConfirmBtn(){
        binding.btnConfirmService.setOnClickListener {
           onConfirmBtnClick()
        }
    }

    private fun onConfirmBtnClick() {
        if(userSelectedClaimType==null) {
            showErrorMsgDialog(getString(R.string.please_select_item))
            return
        }
        val intent = Intent(context, WithDrawActivity::class.java)
        intent.putExtra("walletValue", walletValue)
        intent.putExtra("ClaimResponse", userSelectedClaimType)
        intent.putExtra("minTransaction", userSelectedClaimType?.getMinTransaction())
        intent.putExtra("maxTransaction", userSelectedClaimType?.getMaxTransaction())
        if (userSelectedClaimType?.claimType == ClaimType.STCPay.value){
            intent.putExtra("destination",  "StcFragment")
        }else {
            intent.putExtra("destination", "accounts")
        }
        startActivity(intent)
        dialog?.dismiss()
    }

    companion object {
        private  val dialog = WithDrawAvailableServicesDialog()
        fun showDialog(fm: FragmentManager, list: List<ClaimResponse>, walletValue: Double){
            dialog.availableClaimList = list
            dialog.walletValue = walletValue
            dialog.show(fm,dialog.tag)
        }
    }

}