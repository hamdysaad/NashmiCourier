package com.mnasat.nashmi.courier.presentation.suggestcomplain

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHelpBinding
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.presentation.utiles.FROM_CHAT_ACTIONS
import com.mnasat.nashmi.courier.presentation.utiles.MAKE_COMPLAINT_BUNDLE
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.shgardi.basecore.presentation.bases.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SuggestAndComplainActivity : BaseActivity<FragmentHelpBinding>(), View.OnClickListener {


    private val viewModel: SuggestAndComplainViewModel by viewModels()
    private var requestRequest: ComplainsRequest? = null
    private var isValied = false
    private var chatActionsIntent: Intent? = null

    override val layoutRes: Int
        get() = R.layout.fragment_help

    override fun initUI(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_help)

        binding.toolbarLayout.ibNotification.visibility = View.GONE
        binding.toolbarLayout.ibMenuMainFragment.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_back))
        binding.toolbarLayout.tvCustomToolbarText.text = getString(R.string.suggestions)

        chatActionsIntent = intent
        if (chatActionsIntent?.getStringExtra(MAKE_COMPLAINT_BUNDLE) == FROM_CHAT_ACTIONS) {
            binding.complainAndSuggestContainer.visibility = View.GONE
            binding.rvOrders.visibility = View.GONE
            binding.orderNumbersContainer.visibility = View.GONE
            binding.tvOrderNumber.visibility = View.VISIBLE
            binding.tvOrderNumber.text = ""
        }
        checkTextChanges(binding.etComplainAddress)
        checkTextChanges(binding.etComment)

        //observer for both suggest and complain
        viewModel.suggestResponse.observe(this, Observer {
            if (it != null) {
                binding.progressBar.visibility = View.GONE
                binding.btnSend.isEnabled = false
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                finish()
            }
        })

        viewModel.observeResponseMessage.observe(this, Observer {
            if (it != null)
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        })

        viewModel.suggestStatusCode.observe(this, Observer {
            if (it != null && (it == 400 || it == 500))
                Toast.makeText(this, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT)
                    .show()
        })

        checkKeypadVisibility()
        binding.tvSuggest.setOnClickListener(this)
        binding.btnSend.setOnClickListener(this)
        binding.toolbarLayout.ibMenuMainFragment.setOnClickListener(this)
    }

    private fun checkKeypadVisibility() {
        //check keypad visibility
        val rootView = binding.root
        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val r = Rect()
            rootView.getWindowVisibleDisplayFrame(r)
            val screenHeight = rootView.rootView.height
            val keypadHeight = screenHeight - r.bottom
            if (keypadHeight > screenHeight * 0.15) {
                if (binding.rvOrders.visibility == View.VISIBLE) {
                    binding.dummyView.visibility = View.GONE
                } else {
                    binding.dummyView.visibility = View.INVISIBLE
                    binding.btnSend.visibility = View.INVISIBLE
                }
            } else {
                binding.dummyView.visibility = View.GONE
                binding.btnSend.visibility = View.VISIBLE
            }
        }
    }


    private fun suggest() {
        binding.progressBar.visibility = View.VISIBLE
        requestRequest = ComplainsRequest()
        requestRequest?.title = binding.etComplainAddress.text.toString()
        requestRequest?.description = binding.etComment.text.toString()
        viewModel.sendSuggest(requestRequest!!)
    }


    override fun onClick(v: View?) {
        when (v) {
            binding.toolbarLayout.ibMenuMainFragment ->
                finish()
            binding.btnSend -> {
                if (checkTextEntriesLength()) {
                    //complain
                    if (NetworkingUtils.isNetworkConnected)
                        suggest()
                    else
                        Toast.makeText(
                            this,
                            getString(R.string.no_internet_connection),
                            Toast.LENGTH_SHORT
                        ).show()
                }
            }
        }
    }


    private fun checkTextChanges(view: TextView) {
        view.addTextChangedListener(afterTextChanged = {
            if (view.text.toString().isNotEmpty()) checkValidation()

            if (view == binding.etComplainAddress)
                if (binding.tvTitleError.visibility == View.VISIBLE) binding.tvTitleError.visibility = View.GONE

            if (view == binding.etComment) {
                if (binding.tvCommentError.visibility == View.VISIBLE) binding.tvCommentError.visibility = View.GONE
                binding.tvNumber.text = "" + view.text.trim().length + "/300"
            }
        })
    }

    private fun checkValidation() {
        if (binding.etComplainAddress.text.toString().trim().length >= 3 && binding.etComment.text.toString()
                .trim().length >= 15
        ) {
            binding.btnSend.background = ContextCompat.getDrawable(this, R.drawable.accept_button_bg)
            isValied = true
        } else {
            binding.btnSend.background = ContextCompat.getDrawable(this, R.drawable.unactive_btn_rounded_bg)
            isValied = false
        }
    }

    private fun checkTextEntriesLength(): Boolean {
        var isTitleValid = true
        var isCommentValid = true
        if (binding.etComplainAddress.text.toString().trim().length < 3) {
            binding.tvTitleError.visibility = View.VISIBLE
            isTitleValid = false
        }
        if (binding.etComment.text.toString().trim().length < 15) {
            binding.tvCommentError.visibility = View.VISIBLE
            isCommentValid = false
        }
        return isTitleValid && isCommentValid

    }

}
