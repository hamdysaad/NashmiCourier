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
    private val pageState = MutableLiveData(0)

    override fun initUI(savedInstanceState: Bundle?) {
        binding.listener = this
        skipButtonCounter()
        observeUiState()
        enableFullScreen(this)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
    }

    private fun observeButtons(size: Int) {
        pageState.observe(this) {
            when (it) {
                0 -> {
                    binding.nextView.visibility = View.VISIBLE
                    binding.getStart.visibility = View.GONE
                    binding.backView.visibility = View.GONE
                }
                size - 1 -> {
                    binding.nextView.visibility = View.GONE
                    binding.getStart.visibility = View.VISIBLE
                    binding.backView.visibility = View.VISIBLE
                }
                else -> {
                    binding.backView.visibility = View.VISIBLE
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
                if(it.list.isEmpty()){
                    finish()
                    return@collectLatest
                }
                initFragments(it.list)
                viewModel.introList = it.list
                viewModel.setIsWatchedIntro()
                observeButtons(it.list.size)
            }
        }
    }

    private fun initFragments(list: List<IntroUiState.IntroItemsUiState>) {

        fragments.clear()
        repeat(list.size) {
            fragments.add(IntroFragment.newInstance(it))
        }
        initAddFragment()
    }

    private fun initAddFragment() {
        addFragment(currentPosition, 1)
    }

    private fun addNextFragment() {
        if (currentPosition != fragments.size - 1) {
            addFragment(++currentPosition, 1)
        }
    }

    private fun addPreviousFragment() {
        if (currentPosition != 0) {
            addFragment(--currentPosition, 0)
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
            replace(R.id.intro_fragment_container, fragment)
        }
        binding.rvDotIndicator.adapter = DotIndicatorAdapter(fragments.size, position, this)
        pageState.value = position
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

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopAudio()
    }
}