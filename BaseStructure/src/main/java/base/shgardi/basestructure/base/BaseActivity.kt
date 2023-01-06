@file:Suppress("UNCHECKED_CAST")

package base.shgardi.basestructure.base

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.marginEnd
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.defaults.*
import base.shgardi.basestructure.interfaces.*
import base.shgardi.basestructure.localization.LocaleHelper
import base.shgardi.basestructure.utils.KeyboardUtils
import base.shgardi.basestructure.utils.adjustFontScale
import base.shgardi.basestructure.utils.initFireBaseRemoteConfig
import com.google.firebase.FirebaseApp
import com.tapadoo.alerter.Alerter
import java.lang.Exception

abstract class BaseActivity<T : ViewDataBinding> : AppCompatActivity() {


    protected var dialogLoading: IDialogLoading? = null
    protected var dialogAlert: IDialogAlert?      = null
    protected var wrapLoading: IWrapLoading?      = null
    protected var wrapError: IWrapError?          = null
    protected var wrapEmptyData: IWrapEmptyData?  = null


    lateinit var binding: T

    fun isBindingInitialized() = ::binding.isInitialized

    @get:LayoutRes
    protected abstract val layoutRes: Int

    @get:StringRes
    protected open val okString: Int? = null
    protected open val yesString: Int? = null
    protected open val noString:  Int? = null

    protected abstract fun initUI(savedInstanceState: Bundle?)

    override fun onCreate(savedInstanceState: Bundle?) {
        onAttachLocalization()
        adjustFontScale()
        super.onCreate(savedInstanceState)
        init()
        setActivityContentView(this)
        initUI(savedInstanceState)
    }

    open fun onAttachLocalization() {
        LocaleHelper.onAttach(this)
    }

    open fun setActivityContentView(activity  : AppCompatActivity) {
        binding = DataBindingUtil.setContentView(this , layoutRes)
        binding.executePendingBindings()
    }

    protected fun inflateLayout(layout: Int): View? {
        return layoutInflater.inflate(
            layout,
            null,
            false
        )
    }

    open fun init() {
        dialogLoading = LoadingDialog(this)
        dialogAlert = DefaultDialogAlert(
            this,
            okString?.let { getString(it) } ?: "ok",
            yesString?.let { getString(it) } ?: "Yes",
            noString?.let { getString(it) } ?: "No")
        wrapLoading = DefaultWrapLoading(this)
        wrapError = DefaultWrapError(this)
        wrapEmptyData = DefaultWrapEmptyData(this)

        FirebaseApp.initializeApp(applicationContext)
        initFireBaseRemoteConfig()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(attachBase(newBase))
    }

    open fun attachBase(base: Context?): Context? {
        return LocaleHelper.onAttach(base)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        onConfig(newConfig)
        super.onConfigurationChanged(newConfig)
    }

    open fun onConfig(newConfig: Configuration) {
        LocaleHelper.onAttach(this)
    }


    /**
     * Show dialog loading
     */
    open fun showDialogLoading() {
        runOnUiThread {
            try {
                dialogLoading?.showLoading()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }


    /**
     * Hide dialog loading
     */
    open fun hideDialogLoading() {
        runOnUiThread {
            try {
                dialogLoading?.hideLoading()
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }


    fun hideKeyboard() {
        KeyboardUtils.hideKeyboard(this)
    }

    fun hideKeyboardOutSide(view: View) {
        KeyboardUtils.hideKeyBoardWhenClickOutSide(view, this)
    }

    fun hideKeyboardOutSideText(view: View) {
        KeyboardUtils.hideKeyBoardWhenClickOutSideText(view, this)
    }


    fun <VH : RecyclerView.ViewHolder> setUpRcv(
        rcv: RecyclerView,
        adapter: RecyclerView.Adapter<VH>
    ) {
        rcv.setHasFixedSize(true)
        rcv.layoutManager = LinearLayoutManager(this)
        rcv.adapter = adapter
    }

    fun <VH : RecyclerView.ViewHolder> setUpRcv(
        rcv: RecyclerView, adapter:
        RecyclerView.Adapter<VH>,
        isHasFixedSize: Boolean,
        isNestedScrollingEnabled: Boolean
    ) {
        rcv.setHasFixedSize(isHasFixedSize)
        rcv.layoutManager = LinearLayoutManager(this)
        rcv.adapter = adapter
        rcv.isNestedScrollingEnabled = isNestedScrollingEnabled
    }

    fun <VH : RecyclerView.ViewHolder> setUpRcv(
        rcv: RecyclerView,
        adapter: RecyclerView.Adapter<VH>,
        isNestedScrollingEnabled: Boolean
    ) {
        rcv.setHasFixedSize(true)
        rcv.layoutManager = LinearLayoutManager(this)
        rcv.adapter = adapter
        rcv.isNestedScrollingEnabled = isNestedScrollingEnabled
    }

    open fun clearAllBackStack() {
        val fm = supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }


    open fun addFragment(fragment: Fragment, id: Int, addToBackStack: Boolean) {

        if (supportFragmentManager.findFragmentByTag(fragment.javaClass.simpleName) != null)
            return
        addFragment(supportFragmentManager, fragment, id, addToBackStack)
    }


    //Add Fragment by fragmentManager
    open fun addFragment(
        fragmentManager: FragmentManager,
        fragment: Fragment,
        id: Int,
        addToBackStack: Boolean
    ) {

        if (supportFragmentManager.findFragmentByTag(fragment.javaClass.simpleName) != null)
            return

        val transaction = fragmentManager.beginTransaction()

        transaction.add(id, fragment, fragment.javaClass.simpleName)

        if (addToBackStack)
            transaction.addToBackStack(fragment.javaClass.simpleName)

        transaction.commit()

    }

    open fun replaceFragment(fragment: Fragment, id: Int, addToBackStack: Boolean) {
        if (supportFragmentManager.findFragmentByTag(fragment.javaClass.simpleName) != null)
            return
        replaceFragment(supportFragmentManager, fragment, id, addToBackStack)
    }

    open fun replaceFragment(
        fragmentManager: FragmentManager,
        fragment: Fragment,
        id: Int,
        addToBackStack: Boolean
    ) {

        if (supportFragmentManager.findFragmentByTag(fragment.javaClass.simpleName) != null)
            return

        val transaction = fragmentManager.beginTransaction()


        if (addToBackStack)
            transaction.addToBackStack(fragment.javaClass.canonicalName)

        transaction.replace(id, fragment, fragment.javaClass.canonicalName)
        transaction.commit()
    }

    /**
     * show message dialog
     */
//    open fun showInfoMsgDialog(message: String?) {
//        if (message == null) return
//
//        try {
//            runOnUiThread { dialogAlert?.showInfoMsg(message) }
//        } catch (ex: Exception) {
//        }
//
//    }

    /**
     * show message dialog
     */
//    open fun showSuccessMsgDialog(message: String?) {
//        if (message == null) return
//
//        try {
//            runOnUiThread { dialogAlert?.showSuccessMsg(message) }
//        } catch (ex: Exception) {
//        }
//
//    }

//    open fun showSuccessMsgDialog(message: String?, onYesClick: () -> Unit) {
//        if (message == null) return
//
//        try {
//            runOnUiThread { dialogAlert?.showSuccessMsg(message, onYesClick = onYesClick) }
//        } catch (ex: Exception) {
//        }
//
//
//    }

    /**
     * show Error message dialog
     */
//    open fun showErrorMsgDialog(message: String?) {
//        if (message == null) return
//
//        try {
//            runOnUiThread { dialogAlert?.showErrorMsg(message) }
//        } catch (ex: Exception) {
//        }
//
//
//    }

    /**
     * show Warning message dialog
     */
//    open fun showWarningMsgDialog(message: String?) {
//        if (message == null) return
//        try {
//            runOnUiThread { dialogAlert?.showWarningMsg(message) }
//        } catch (ex: Exception) {
//        }
//
//
//    }

    /**
     * Show confirm message dialog loading
     */
//    open fun showConfirmMessagDialog(message: String?, yesAction: () -> Unit) {
//        if (message == null) return
//
//
//        try {
//            runOnUiThread {
//                dialogAlert?.showConfirmationMsg(message, object : ConfirmHandler {
//                    override fun onConfirmed() {
//                        yesAction.invoke()
//                    }
//                })
//            }
//        } catch (ex: Exception) {
//        }
//
//
//    }

//    open fun showConfirmMessagDialog(
//        message: String?,
//        yesAction: () -> Unit,
//        onCancelClick: () -> Unit
//    ) {
//        if (message == null) return
//
//        try {
//            runOnUiThread {
//                dialogAlert?.showConfirmationMsg(message, object : ConfirmHandler {
//                    override fun onConfirmed() {
//                        yesAction.invoke()
//                    }
//                }, onDismissHandel = onCancelClick)
//            }
//        } catch (ex: Exception) {
//        }
//    }


    open fun wrapingLoading(root: ViewGroup?) {
        runOnUiThread {
            wrapLoading?.addLoadingView(root)
        }

    }

    open fun wrapinError(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (() -> Unit)? = null
    ) {

        runOnUiThread {
            wrapError?.addErrorView(root, msg, object : OnRetryClick {
                override fun onRetry() {
                    onRetryClick?.invoke()
                }

            })
        }

    }

    open fun wrapinEmptyData(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (() -> Unit)? = null
    ) {

        runOnUiThread {

            if (msg == null)
                wrapEmptyData?.addEmptyView(root)
            else wrapEmptyData?.addEmptyView(root, msg)
        }
    }


    val errMsg = "error"

// Alerter

    open fun showInfoMsgDialog(
        message: String?,
        backgroundRes: Int = R.color.info,
        text_style: Int = R.style.alert_info_style,
        icon_tint_color: Int = R.color.black
    ) {
        if (message == null) return
        Alerter.create(this)
            .setText(message)
            .setTextAppearance(text_style)
            .setIcon(R.drawable.alerter_ic_face)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .show()
    }

    open fun showWarningMsgDialog(
        message: String?,
        backgroundRes: Int = R.color.warning,
        text_style: Int = R.style.alert_warning_style,
        icon_tint_color: Int = R.color.white
    ) {
        if (message == null) return
        Alerter.create(this)
            .setText(message)
            .setTextAppearance(text_style)
            .setIcon(R.drawable.warning_inbox)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .show()
    }

    open fun showErrorMsgDialog(
        dataLayerError: DataLayerError?,
        backgroundRes: Int = R.color.warning,
        text_style: Int = R.style.alert_error_style,
        icon_tint_color: Int = R.color.white
    ) {
        showErrorMsgDialog(
            dataLayerError?.getMessage(this),
            backgroundRes,
            text_style,
            icon_tint_color
        )
    }

    open fun showErrorMsgDialog(
        messageRes: Int,
        backgroundRes: Int = R.color.warning,
        text_style: Int = R.style.alert_error_style,
        icon_tint_color: Int = R.color.white
    ) {
        showErrorMsgDialog(
            getString(messageRes),
            backgroundRes,
            text_style,
            icon_tint_color
        )
    }

    open fun showErrorMsgDialog(
        message: String?,
        backgroundRes: Int = R.color.error_color,
        text_style: Int = R.style.alert_error_style,
        icon_tint_color: Int = R.color.white
    ) {
        if (message == null) return
        Alerter.create(this)
            .setText(message)
            .setTextAppearance(text_style)
            .setIcon(R.drawable.ic_api_warning)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .show()
    }

    open fun showSuccessMsgDialog(
        message: String?, backgroundRes: Int = R.color.green,
        text_style: Int = R.style.alert_success_style,
        icon_tint_color: Int = R.color.white
    ) {
        if (message == null) return
        Alerter.create(this)
            .setText(message)
            .setTextAppearance(text_style)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .setIcon(R.drawable.ic_success)
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .show()
    }

    open fun showSuccessMsgDialog(
        message: String?,
        backgroundRes: Int = R.color.green,
        text_style: Int = R.style.alert_success_style,
        icon_tint_color: Int = R.color.white,
        yesActionBackgroundRes: Int = R.style.positive_button,
        onYesClick: () -> Unit,
    ) {
        if (message == null) return

        Alerter.create(this)
            .setText(message)
            .setIcon(R.drawable.ic_success)
            .setTextAppearance(text_style)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .addButton(yesString?.let { getString(it) } ?: "Yes", yesActionBackgroundRes) {
                onYesClick()
            }
            .show()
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
        if (message == null) return

        Alerter.create(this)
            .setText(message)
            .setIcon(R.drawable.ic_success)
            .setTextAppearance(text_style)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .enableVibration(true)
            .setDismissable(true)
            .addButton(yesString?.let { getString(it) } ?: "Yes",
                yesActionBackgroundRes) {
                yesAction()
            }
            .addButton(noString?.let { getString(it) } ?: "No", onCancelBackgroundRes) {
                onCancelClick()
            }
            .show()
    }

    open fun showConfirmMessagDialog(
        message: String?,
        backgroundRes: Int = R.color.green,
        text_style: Int = R.style.alert_success_style,
        icon_tint_color: Int = R.color.white,
        yesActionBackgroundRes: Int = R.style.positive_button,
        yesAction: () -> Unit
    ) {
        if (message == null) return

        Alerter.create(this)
            .setText(message)
            .setIcon(R.drawable.ic_success)
            .setTextAppearance(text_style)
            .setIconColorFilter(resources.getColor(icon_tint_color))
            .setBackgroundColorRes(backgroundRes)
            .enableClickAnimation(true)
            .enableSwipeToDismiss()
            .setDismissable(true)
            .addButton(yesString?.let { getString(it) } ?: "Yes", yesActionBackgroundRes) {
                yesAction()
            }
            .show()
    }


}