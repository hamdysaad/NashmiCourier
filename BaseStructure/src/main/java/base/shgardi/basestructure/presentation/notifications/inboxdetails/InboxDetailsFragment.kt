package base.shgardi.basestructure.presentation.notifications.inboxdetails

import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseFragment
import base.shgardi.basestructure.databinding.FragmentInboxBinding
import base.shgardi.basestructure.databinding.FragmentInboxContentBinding
import base.shgardi.basestructure.presentation.notifications.inbox.InboxUiState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InboxDetailsFragment : AppBaseFragment<FragmentInboxContentBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_inbox_content

    override fun initUI(savedInstanceState: Bundle?) {
        val inbox: InboxUiState = requireArguments().getParcelable(INBOX_TAG)!!

        binding.tvTitleNotify.text = inbox.date
        binding.tvTitleInboxItem.text = inbox.title.ifEmpty { getString(R.string.label_from_shgardi) }
        binding.tvTextInboxItem.text = inbox.body

        binding.backButton.setOnClickListener {
            activity?.onBackPressed()
        }
    }


    companion object {
        private const val INBOX_TAG = "inbox"

        fun newInstance(inbox: InboxUiState): InboxDetailsFragment {
            val bundle = Bundle().apply {
                putParcelable(INBOX_TAG, inbox)
            }
            val fragment = InboxDetailsFragment()
            fragment.arguments = bundle
            return fragment
        }
    }
}