package base.shgardi.basestructure.presentation.dialogs.complaintandsuggestions

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data.identity.getAppName
import base.shgardi.basestructure.databinding.FragmentComplaintSuggestionBottomSheetBinding
import base.shgardi.basestructure.utils.getDeviceName
import base.shgardi.basestructure.utils.getVersionName
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ComplaintSuggestionBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentComplaintSuggestionBottomSheetBinding

    @Inject
    lateinit var auth: ShgardiAuthenticate

    @Inject
    lateinit var profilePref: ProfilePref

    private var type = COMPLAINT

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentComplaintSuggestionBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rg.setOnCheckedChangeListener { _, p1 ->
            when (p1) {
                R.id.rb_complaint -> {
                    type = COMPLAINT
                }

                R.id.rb_suggestion -> {
                    type = SUGGESTION
                }
            }
        }

        binding.rbComplaint.isChecked = true

        binding.btnComplaint.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setMessage(
                    if (type == COMPLAINT) getString(R.string.complaints_popup) else getString(
                        R.string.suggestion_popup
                    )
                )
                .setPositiveButton(
                    getString(R.string.ok_button)
                ) { _, _ ->
                    sendEmail(
                        subject = if (type == COMPLAINT) getString(R.string.complaints) else getString(
                            R.string.suggestion
                        ),
                        toEmail = requireArguments().getString(TO_EMAIL, ""),
                        body = prepareBody(
                            requireArguments().getInt(
                                USER_TYPE_ID,
                                UserType.USER.typeId
                            )
                        )
                    )
                    this@ComplaintSuggestionBottomSheetFragment.dismiss()
                }.show()
        }
    }


    fun sendEmail(
        subject: String,
        toEmail: String,
        body: String
    ) {

        if (isAdded.not())
            return

        val sendMail = Intent(Intent.ACTION_SENDTO)
        sendMail.data = Uri.parse("mailto:")
        val intent = Intent(Intent.ACTION_SEND)
        intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(toEmail))
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        intent.putExtra(Intent.EXTRA_TEXT, body)
        intent.selector = sendMail
        startActivity(intent)
    }

    private fun prepareBody(userTypeId: Int): String {

        //Device Info
        val bodyInfo = StringBuilder("\n\n\n\nDevice type: Android").appendLine()
        bodyInfo.append("Device model: ").appendLine(getDeviceName())
        bodyInfo.append("OS: Android ").appendLine(android.os.Build.VERSION.SDK_INT)
        bodyInfo.appendLine()

        //App Info
        bodyInfo.append("App: ").appendLine(UserType.getType(userTypeId).getAppName())
        bodyInfo.append("App Version: ").appendLine(requireContext().getVersionName())
        bodyInfo.appendLine()

        //UserIngo
        if (auth.isLoggedIn())
            with(profilePref.getUserInfo()) {
                email?.let { bodyInfo.append("Email: ").appendLine(it) }
                phoneNumber?.let { bodyInfo.append("Phone number: ").appendLine(it) }
                id?.let { bodyInfo.append("User id: ").appendLine(it) }
            }

        bodyInfo.appendLine("------------------------------------------------")
            .appendLine()

        return bodyInfo.toString()
    }


    companion object {
        private const val USER_TYPE_ID = "userTypeId"
        private const val TO_EMAIL = "toEmail"

        private const val COMPLAINT = 1
        private const val SUGGESTION = 2

        private const val TAG = "ComplaintSuggestionBott"

        fun show(fm: FragmentManager, userTypeId: Int, toEmail: String) {
            ComplaintSuggestionBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putInt(USER_TYPE_ID, userTypeId)
                    putString(TO_EMAIL, toEmail)
                }
            }.show(fm, TAG)
        }

    }
}