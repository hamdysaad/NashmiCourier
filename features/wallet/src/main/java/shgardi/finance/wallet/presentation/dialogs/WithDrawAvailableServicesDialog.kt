package shgardi.finance.wallet.presentation.dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.WithdrawServicesDialogBinding
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType
import shgardi.finance.wallet.presentation.withdraw.bankaccount.WithDrawActivity

class WithDrawAvailableServicesDialog: BottomSheetDialogFragment() {

 //   var dialog: Dialog? = null
//    var ncb: ClaimResponse? = null
//    var stc: ClaimResponse? = null
    private var walletValue: Double = 0.0
    private var availableClaimList: List<ClaimResponse> = emptyList()
    private var userSelectedClaimType: ClaimResponse? = null
//    private var cl_ncb: ConstraintLayout? = null
//    private var cl_stc: ConstraintLayout? = null
//    private var btnConfirm: Button? = null
//    private var radioButtonNcb: RadioButton? = null
//    private var radioButtonStc: RadioButton? = null
  //  var context: Context? = null

   // var textVat: TextView? = null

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
        adapter = WithdrawAvailableServicesAdapter(list){
            userSelectedClaimType = list[it]
        }
        binding.rvWithdraw.adapter = adapter

    }

    private fun initConfirmBtn(){
        binding.btnConfirmService.setOnClickListener {
//            adapter.onItemClick = {
//                userSelectedClaimType = availableClaimList[it]
//            }
            val intent = Intent(context, WithDrawActivity::class.java)
            Log.d("userSelectedClaimType", userSelectedClaimType.toString())
            if (userSelectedClaimType?.claimType == ClaimType.STCPay.value){
                intent.putExtra("destination",  "StcFragment")
                intent.putExtra("finalCommission", userSelectedClaimType?.getFinalCommission())
                intent.putExtra("minTransaction", userSelectedClaimType?.getMinTransaction())
                intent.putExtra("maxTransaction", userSelectedClaimType?.getMaxTransaction())
            }else {
                intent.putExtra("destination", "accounts")
            }
            intent.putExtra("walletValue", walletValue)

            startActivity(intent)
            dialog?.dismiss()
        }

    }



//    init {
//        init()
//    }
//
//    fun init() {
//        dialog = BottomSheetDialog(activity)
//        context = activity
//        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
//        dialog?.setContentView(R.layout.withdraw_services_dialog)
//        dialog?.setCancelable(true)


//        cl_ncb = dialog?.findViewById(R.id.cl_ncb)
//        cl_stc = dialog?.findViewById(R.id.cl_stc)
//        btnConfirm = dialog?.findViewById(R.id.btnConfirmService)
//        radioButtonNcb = dialog?.findViewById(R.id.radioButtonNcb)
//        radioButtonStc = dialog?.findViewById(R.id.radioButtonStc)
//        textVat = dialog?.findViewById(R.id.type_tip)
//
//        radioButtonNcb?.setOnClickListener {
//            cl_ncb?.performClick()
//        }
//
//        radioButtonStc?.setOnClickListener {
//            cl_stc?.performClick()
//        }
//
//        cl_ncb?.setOnClickListener {
//            radioButtonNcb?.isChecked = true
//            radioButtonStc?.isChecked = false
//            btnConfirm?.isEnabled = true
//        }
//
//        cl_stc?.setOnClickListener {
//            radioButtonStc?.isChecked = true
//            radioButtonNcb?.isChecked = false
//            btnConfirm?.isEnabled = true
//        }

//        btnConfirm?.setOnClickListener {
//            val intent = Intent(context, WithDrawActivity::class.java)
////            if (radioButtonNcb?.isChecked == true)
////                intent.putExtra("destination", "accounts")
////            if (radioButtonStc?.isChecked == true) {
////                intent.putExtra("destination", "StcFragment")
////            }
////            intent.putExtra("finalCommission", stc?.getFinalCommission())
////            intent.putExtra("minTransaction", stc?.getMinTransaction())
////            intent.putExtra("maxTransaction", stc?.getMaxTransaction())
//            intent.putExtra("walletValue", walletValue)
//
//            (activity as? WalletCourierActivity)?.startActivity(intent)
//            dialog?.dismiss()
//
//        }
//
//        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//
//    }

 //  fun showDialog(ncb: ClaimResponse?, stc: ClaimResponse?, walletValue: Double) {
//        if (ncb?.isAvailable == false)
//            cl_ncb?.visibility = View.GONE
//
//        if (stc?.isAvailable == false)
//            cl_stc?.visibility = View.GONE
//
//        this.ncb = ncb
//        this.stc = stc

//        textVat?.text = String.format(
//            context?.getString(R.string.transaction_fee).orEmpty(),
//            stc?.getFinalCommission()?.toString()?.plus("%")
//        )
//        this.walletValue = walletValue
//        if (dialog?.isShowing == true) return
//
//        if (!activity.isFinishing)
//            if (!dialog?.isShowing!!)
//                dialog?.show()
  //  }

    companion object {
        private  val dialog = WithDrawAvailableServicesDialog()
        fun showDialog(fm: FragmentManager, list: List<ClaimResponse>, walletValue: Double){
            dialog.availableClaimList = list
            dialog.walletValue = walletValue
            dialog.show(fm,dialog.tag)
        }
    }

//    override fun onItemClicked(response: ClaimResponse) {
//        userSelectedClaimType = response
//    }

}