package base.shgardi.basestructure.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import java.lang.Exception

abstract class BaseFragment<D : ViewDataBinding> : Fragment() {

    var isShown: Boolean = false

    protected lateinit var binding: D


    @get:LayoutRes
    protected abstract val layoutRes: Int

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, layoutRes, container, false)
        initUI(savedInstanceState)
        binding.executePendingBindings()
        return binding.root
    }

    protected fun inflateLayout(layout: Int): View? {
        return layoutInflater.inflate(
                layout,
                null,
                false
        )
    }

    protected abstract fun initUI(savedInstanceState: Bundle?)

    fun <VH : RecyclerView.ViewHolder> setUpRcv(
            rcv: RecyclerView,
            adapter: RecyclerView.Adapter<VH>
    ) {
        rcv.setHasFixedSize(true)
        rcv.layoutManager = LinearLayoutManager(context)
        rcv.adapter = adapter
    }

    fun <VH : RecyclerView.ViewHolder> setUpRcv(
            rcv: RecyclerView, adapter:
            RecyclerView.Adapter<VH>,
            isHasFixedSize: Boolean,
            isNestedScrollingEnabled: Boolean
    ) {
        rcv.setHasFixedSize(isHasFixedSize)
        rcv.layoutManager = LinearLayoutManager(context)
        rcv.adapter = adapter
        rcv.isNestedScrollingEnabled = isNestedScrollingEnabled
    }

    fun <VH : RecyclerView.ViewHolder> setUpRcv(
            rcv: RecyclerView, adapter:
            RecyclerView.Adapter<VH>,
            isNestedScrollingEnabled: Boolean
    ) {
        rcv.setHasFixedSize(true)
        rcv.layoutManager = LinearLayoutManager(context)
        rcv.adapter = adapter
        rcv.isNestedScrollingEnabled = isNestedScrollingEnabled
    }

    open fun addFragment(
            fragment: Fragment,
            id: Int,
            addToBackStack: Boolean
    ) {

        val activity = activity
        if (activity is BaseActivity<*>)
            activity.addFragment(fragment, id, addToBackStack)
    }

    open fun addFragment(
            fragmentManager: FragmentManager,
            fragment: Fragment,
            id: Int,
            addToBackStack: Boolean
    ) {

        val activity = activity
        if (activity is BaseActivity<*>)
            activity.addFragment(fragmentManager, fragment, id, addToBackStack)
    }


    open fun replaceFragment(
            fragment: Fragment,
            id: Int,
            addToBackStack: Boolean
    ) {
        try {
            val activity = activity
            if (activity is BaseActivity<*>)
                activity.replaceFragment(fragment, id, addToBackStack)
        } catch (e: Exception) {
        }
    }

    open fun replaceFragment(
            fragmentManager: FragmentManager,
            fragment: Fragment,
            id: Int,
            addToBackStack: Boolean
    ) {

        val activity = activity
        if (activity is BaseActivity<*>)
            activity.replaceFragment(fragmentManager, fragment, id, addToBackStack)
    }

    fun hideKeyboard() {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.hideKeyboard()
            }
        }
    }

    open fun showDialogLoading() {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.showDialogLoading()
            }
        }
    }

    open fun hideDialogLoading() {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.hideDialogLoading()
            }
        }
    }

    open fun showErrorMsgDialog(
            message: String?, backgroundRes: Int = R.color.error_color,
            text_style: Int = R.style.alert_error_style,
            icon_tint_color: Int = R.color.white
    ) {

        if (message == null) return

        activity?.let {
            if (it is BaseActivity<*>) {
                it.showErrorMsgDialog(message, backgroundRes, text_style, icon_tint_color)
            }
        }
    }

    open fun showSuccessMsgDialog(
            message: String?, backgroundRes: Int = R.color.green,
            text_style: Int = R.style.alert_success_style,
            icon_tint_color: Int = R.color.white
    ) {

        if (message == null) return

        activity?.let {
            if (it is BaseActivity<*>) {
                it.showSuccessMsgDialog(message, backgroundRes, text_style, icon_tint_color)
            }
        }
    }

    open fun showSuccessMsgDialog(
            message: String?,
            backgroundRes: Int = R.color.green,
            text_style: Int = R.style.alert_success_style,
            icon_tint_color: Int = R.color.white,
            yesActionBackgroundRes: Int = R.style.positive_button,
            onYesClick: () -> Unit
    ) {

        if (message == null) return

        activity?.let {
            if (it is BaseActivity<*>) {
                it.showSuccessMsgDialog(
                        message,
                        backgroundRes,
                        text_style,
                        icon_tint_color,
                        yesActionBackgroundRes,
                        onYesClick
                )
            }
        }
    }

    open fun showInfoMsgDialog(
            message: String?,
            backgroundRes: Int = R.color.info,
            text_style: Int = R.style.alert_info_style,
            icon_tint_color: Int = R.color.black
    ) {

        if (message == null) return

        activity?.let {
            if (it is BaseActivity<*>) {
                it.showInfoMsgDialog(
                        message = message,
                        backgroundRes = backgroundRes,
                        text_style = text_style,
                        icon_tint_color = icon_tint_color
                )
            }
        }
    }

    open fun showWarningMsgDialog(
            message: String?, backgroundRes: Int = R.color.info,
            text_style: Int = R.style.alert_warning_style,
            icon_tint_color: Int = R.color.black
    ) {

        if (message == null) return

        activity?.let {
            if (it is BaseActivity<*>) {
                it.showWarningMsgDialog(
                        message = message,
                        backgroundRes = backgroundRes,
                        text_style = text_style,
                        icon_tint_color = icon_tint_color
                )
            }
        }
    }

    fun showConfirmMessagDialog(
            message: String?,
            backgroundRes: Int = R.color.green,
            text_style: Int = R.style.alert_success_style,
            icon_tint_color: Int = R.color.white,
            yesActionBackgroundRes: Int = R.style.positive_button,
            yesAction: () -> Unit
    ) {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.showConfirmMessagDialog(
                        message,
                        backgroundRes,
                        text_style,
                        icon_tint_color,
                        yesActionBackgroundRes,
                        yesAction
                )
            }
        }
    }

    open fun showConfirmMessagDialog(
            message: String?,
            backgroundRes: Int = R.color.green,
            text_style: Int = R.style.alert_success_style,
            icon_tint_color: Int = R.color.white,
            onCancelBackgroundRes: Int = R.style.AlertButton,
            yesActionBackgroundRes: Int = R.style.positive_button,
            onCancelClick: () -> Unit,
            yesAction: () -> Unit,
    ) {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.showConfirmMessagDialog(
                        message,
                        backgroundRes,
                        text_style,
                        icon_tint_color,
                        onCancelBackgroundRes,
                        yesActionBackgroundRes,
                        onCancelClick,
                        yesAction
                )
            }
        }
    }


    override fun onPause() {
        super.onPause()
        isShown = false
    }


    override fun onResume() {
        super.onResume()

        isShown = true
    }


    open fun wrapingLoading(root: ViewGroup?) {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.wrapingLoading(root)
            }
        }
    }

    open fun wrapingError(
            root: ViewGroup?,
            message: String?,
            onRetryClick: (() -> Unit)? = null
    ) {

        activity?.let {
            if (it is BaseActivity<*>) {
                it.wrapinError(message, root, onRetryClick)
            }
        }
    }

    open fun wrapingEmtyData(
            root: ViewGroup?,
            message: String?,
            onRetryClick: (() -> Unit)? = null
    ) {
        activity?.let {
            if (it is BaseActivity<*>) {
                it.wrapinEmptyData(message, root, onRetryClick)
            }
        }
    }

    open fun onBackPressed(): Boolean {
        return false
    }


}