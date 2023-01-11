package base.shgardi.basestructure.wallet.wallet_transactions

import android.os.Bundle
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.databinding.FragmentTransactionDetailsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletTransactionDetailsFragment : BackToolbarFragment<FragmentTransactionDetailsBinding>() {
    private val args: WalletTransactionDetailsFragmentArgs by navArgs()

    override fun initUI(savedInstanceState: Bundle?) {
        val transactionUiState = args.transactionDetails
        binding.itemUiState = transactionUiState
    }

    override val title: String
        get() = getString(R.string.transaction_details)

    override val layoutRes: Int
        get() = R.layout.fragment_transaction_details

}