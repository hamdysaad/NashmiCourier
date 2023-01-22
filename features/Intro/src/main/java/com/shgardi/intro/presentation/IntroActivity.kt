package com.shgardi.intro.presentation

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.intro.R
import com.shgardi.intro.databinding.ActivityIntroBinding
import com.shgardi.intro.domain.utils.enableFullScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class IntroActivity : BaseActivity<ActivityIntroBinding>(), IntroListener {

    private var currentPosition: Int = 0
    override val layoutRes: Int
        get() = R.layout.activity_intro

    private val viewModel by viewModels<IntroViewModel>()
    val fragments = mutableListOf<Fragment>()
    private val showGetStarted = MutableLiveData(false)

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        skipButtonCounter()
        observeUiState()
        viewModel.getIntroPages()
        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        observeGetStarted()
    }

    private fun handleDotIndicator(dotCount: Int){
        val pageIndicator = binding.pageIndicator
        pageIndicator.initDots(dotCount)
        pageIndicator.firstSelectedDotResource = R.drawable.selected_dot
        pageIndicator.unselectedDotResource = R.drawable.unselected_dot
        pageIndicator.selectedDotResource = R.drawable.selected_dot
    }

    private fun observeGetStarted() {
        showGetStarted.observe(this) {
            when (it) {
                true -> {
                    binding.nextView.visibility = View.GONE
                    binding.getStart.visibility = View.VISIBLE
                }
                false -> {
                    binding.nextView.visibility = View.VISIBLE
                    binding.getStart.visibility = View.GONE
                }
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            viewModel.loadingState().collectLatest {
                if (it) showDialogLoading()
                else hideDialogLoading()
            }
        }

        lifecycleScope.launch {
            viewModel.errorState().collectLatest {
                showErrorMsgDialog(it.first ?: getString(it.second))
            }
        }

        lifecycleScope.launch {
            viewModel.state().collectLatest {
                initFragments(it.list)
                handleDotIndicator(it.list.size+1)
            }
        }
    }

    private fun initFragments(list: List<IntroUiState.IntroItemsUiState>) {
        fragments.clear()
        list.forEach {
            fragments.add(IntroFragment.newInstance(it))
        }
        initAddFragment()
    }

    private fun initAddFragment() {
        addFragment(currentPosition, 1)
        binding.pageIndicator.setDotSelection(currentPosition+1)
    }

    private fun addNextFragment() {
        if (currentPosition != fragments.size - 1){
            addFragment(++currentPosition, 1)
            binding.pageIndicator.setDotSelection(currentPosition+1)
        }
    }

    private fun addPreviousFragment() {
        if (currentPosition != 0) {
            addFragment(--currentPosition, 0)
            binding.pageIndicator.setDotSelection(currentPosition+1)
        }
    }

    private fun skipButtonCounter() {
        object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
            }

            override fun onFinish() {
                binding.btnSkip.visibility = View.VISIBLE
            }
        }.start()
    }

    private fun addFragment(position: Int, action: Int) {
        val fragment = fragments[position]
        supportFragmentManager.commit {
            setCustomAnimations(
                if (action == 1) R.anim.slide_out else R.anim.slide_in, R.anim.fade_in
            )
            replace(R.id.intro_fragment_container , fragment)
        }
        checkPosition(position)
    }

    private fun checkPosition(position: Int) {
        when (position) {
            fragments.size - 1 -> showGetStarted.value = true
            else -> showGetStarted.value = false
        }
    }

    override fun onClickNext() {
        addNextFragment()
    }

    override fun onClickGetStart() {
        finish()
    }

    override fun onClickSkip() {
        finish()
    }

    override fun onClickBack() {
        addPreviousFragment()
    }
}