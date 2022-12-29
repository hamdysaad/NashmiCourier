package base.shgardi.basestructure.presentation.rate

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.ARABIC_SAUDIA
import base.shgardi.basestructure.app_base.ENGLISH_US
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.databinding.FragmentRateOrderBottomSheetBinding
import base.shgardi.basestructure.localization.LocaleHelper
import base.shgardi.basestructure.utils.ScreenResolutionUtils
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class RateOrderBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentRateOrderBottomSheetBinding
    private var openInFullScreen: Boolean = false

    private val viewModel by activityViewModels<RateOrderViewModel>()

    private var listener: RateOrderListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requireArguments().let {
            openInFullScreen = it.getBoolean(OPEN_IN_FULL_SCREEN, false)
            it.getParcelable<UnratedOrderModel>(ORDER_MODEL)?.let { model ->
                viewModel.init(model)
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRateOrderBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (viewModel.orderModel == null) {
            Toast.makeText(requireContext(), R.string.anErrorOccured, Toast.LENGTH_LONG).show()
            dismiss()
            return
        }

        initUi()
    }

    @SuppressLint("SetTextI18n")
    private fun initUi() {
        binding.rateOrderViewModel = viewModel
        val num = viewModel.orderModel!!.orderNumber
        binding.orderNumber.text =
              getString(R.string.order_number_)
        binding.orderNumberr.text = num

        setupRateViewPager()
        observeUiState()
        observeEvents()
    }

    private fun observeEvents() {
        viewModel.events.observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is RateOrderEvents.BACK -> {
                        binding.viewPager.currentItem = binding.viewPager.currentItem - 1
                    }
                    is RateOrderEvents.DISMISS -> {
                        if (event.isRated)
                            listener?.onOrderRated()
                        dismiss()
                    }
                    is RateOrderEvents.NEXT -> binding.viewPager.currentItem =
                        binding.viewPager.currentItem + 1
                }
            }
        }
    }

    private fun observeUiState() {

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.uiState.map { it.isLoading }.distinctUntilChanged().collect {
                if (it) showDialogLoading()
                else hideDialogLoading()
            }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.uiState.map { (it.isError to it.errorMessage) }
                .distinctUntilChangedBy { it.first }.collect {
                    if (it.first) {
                        Toast.makeText(
                            requireContext(),
                            it.second ?: getString(R.string.anErrorOccured),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            viewModel.uiState.collect {
                updateIndicator(it.selectedPage)
                binding.btnBack.setText(it.cancelBtn)
                binding.btnSend.setText(it.nextBtn)
            }
        }
    }

    private fun setupRateViewPager() {
        val usersList = viewModel.getUsersList()

        with(binding.viewPager) {
            isUserInputEnabled = false
            adapter = RatePageAdapter(this@RateOrderBottomSheetFragment, usersList)
            registerOnPageChangeCallback(viewModel.onPageChangeCallback)
        }

        binding.linearIndicator.isVisible = usersList.size > 1
    }

    //TODO use circular indicator library better
    private fun updateIndicator(position: Int) {
        binding.indicator1.setImageResource(if (position == 0) R.color.outrageouse_orange else R.color.palepink)
        binding.indicator2.setImageResource(if (position == 1) R.color.outrageouse_orange else R.color.palepink)
    }


    companion object {

        const val TAG = "RateOrderBottomSheetFra"
        private const val OPEN_IN_FULL_SCREEN = "full_screen"
        private const val ORDER_MODEL = "order_model"

        fun newInstance(
            openInFullScreen: Boolean,
            orderModel: UnratedOrderModel
        ): RateOrderBottomSheetFragment {
            return RateOrderBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(OPEN_IN_FULL_SCREEN, openInFullScreen)
                    putParcelable(ORDER_MODEL, orderModel)
                }
            }
        }

        fun show(
            fm: FragmentManager,
            openInFullScreen: Boolean,
            orderModel: UnratedOrderModel,
            listener: RateOrderListener? = null
        ) {
            val fragment = newInstance(openInFullScreen, orderModel)
            fragment.show(fm, TAG)
            fragment.listener = listener
        }

    }

    //////////// Some helper functions needed for the BottomSheetDialogFragment /////////////////////

    private fun showDialogLoading() {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.showDialogLoading()
            }
        }
    }

    private fun hideDialogLoading() {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.hideDialogLoading()
            }
        }
    }


    @Deprecated("Use RateOrderListener interface")
    var dismissListener: () -> Unit = {}

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        listener?.onFragmentDismissed()
        dismissListener.invoke()
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setWhiteNavigationBar(dialog)
        }

        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            setupFullHeight(openInFullScreen, bottomSheetDialog)
        }
        return dialog
    }

    private fun setupFullHeight(openInFullScreen: Boolean, bottomSheetDialog: BottomSheetDialog) {
        val bottomSheet =
            bottomSheetDialog.findViewById<LinearLayoutCompat>(R.id.sheetContainer)
        val behavior: BottomSheetBehavior<*> = bottomSheetDialog.behavior

        if (openInFullScreen) {
            val layoutParams = bottomSheet!!.layoutParams
            val windowHeight = ScreenResolutionUtils.getWindowHeight(requireActivity())
            if (layoutParams != null) {
                layoutParams.height = windowHeight
            }
            bottomSheet.layoutParams = layoutParams
            behavior.isDraggable = false
        }

        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private fun setWhiteNavigationBar(@NonNull dialog: Dialog) {
        val window: Window? = dialog.window
        if (window != null) {
            val metrics = DisplayMetrics()
            window.windowManager.defaultDisplay.getMetrics(metrics)
            val dimDrawable = GradientDrawable()
            // ...customize your dim effect here
            val navigationBarDrawable = GradientDrawable()
            navigationBarDrawable.shape = GradientDrawable.RECTANGLE
            navigationBarDrawable.setColor(Color.WHITE)
            val layers = arrayOf<Drawable>(dimDrawable, navigationBarDrawable)
            val windowBackground = LayerDrawable(layers)
            windowBackground.setLayerInsetTop(1, metrics.heightPixels)
            window.setBackgroundDrawable(windowBackground)
        }
    }
}