package base.shgardi.basestructure.wallet

import android.os.Bundle
import android.view.View
import androidx.databinding.Observable
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.CourierFragmentWalletBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierWalletFragment : WalletFragment<CourierFragmentWalletBinding>() {

    override val title: String
        get() = getString(R.string.wallet)

    override val layoutRes: Int
        get() = R.layout.courier_fragment_wallet


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        walletAmountObservable.addOnPropertyChangedCallback(object :
            Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                binding.walletAmountProgress.visibility = View.GONE
                binding.tvWalletAmount.text =
                    walletAmountObservable.get().plus(" ").plus(getText(R.string.sar))
            }
        })

        binding.chargeWalletContainer.setOnClickListener {
            openChargeWalletActivity()
        }

        binding.tvTransactions.setOnClickListener {
            openTransactionsFragment()
        }

        binding.withdraw.setOnClickListener {
            if (walletAmount ?: 0f > 0f)
                (activity as AbstractWalletActivity).openWithdraw()
            else
                showErrorMsgDialog(getString(R.string.cant_withdraw))
        }
    }


}