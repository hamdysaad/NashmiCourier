package com.mnasat.nashmi.courier.presentation.home.containers.progress

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHomeProgressContainerBinding
import com.shgardi.basecore.presentation.bases.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeProgressContainerFragment : BaseFragment<FragmentHomeProgressContainerBinding>() {


    override val layoutRes: Int
        get() = R.layout.fragment_home_progress_container

    @Inject
    lateinit var progressContainerHandler: ProgressContainerHandler

    lateinit var adapter: HomeProgressContainerAdapter

    override fun initUI(savedInstanceState: Bundle?) {
        initPagerAdapter()
        initProgressTypesList()
    }

    private fun initPagerAdapter() {
        adapter = HomeProgressContainerAdapter(this@HomeProgressContainerFragment)
        binding.pager.adapter = adapter
    }


    private fun initProgressTypesList() {
        viewLifecycleOwner.lifecycleScope.launch {
            progressContainerHandler.progressTypes.distinctUntilChanged().collectLatest {
                ProgressContainerLogger.i("updating the adapter list: $it")
                adapter.updateList(it)
            }
        }
    }

    companion object {
        const val TAG = "HomeProgressContainerFr"
    }


}