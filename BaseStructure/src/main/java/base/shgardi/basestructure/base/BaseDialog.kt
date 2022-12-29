package base.shgardi.basestructure.base

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.defaults.*
import base.shgardi.basestructure.interfaces.*
import java.lang.Exception


abstract class BaseDialog<T : ViewDataBinding>(val context: Context?) {

    protected var dialogLoading: IDialogLoading? = null
    protected var dialogAlert: IDialogAlert? = null
    protected var wrapLoading: IWrapLoading? = null
    protected var wrapError: IWrapError? = null
    protected var wrapEmptyData: IWrapEmptyData? = null


    @get:StringRes
    protected open val okString: Int? = null

    @get:StringRes
    protected open val yesString: Int? = null

    @get:StringRes
    protected open val noString: Int? = null

    protected var dialog: Dialog? = null

    lateinit var binding: T

    @get:StringRes
    protected open val titleRes: Int? = null

    @get:LayoutRes
    abstract val layoutRes: Int

    open fun isFullWidth(): Boolean = false


    init {
        initDialog()
    }

    private fun initDialog() {

        dialog = createDialog(context, createView(context))

        titleRes?.let { setTitle(it) }

        initUI()
    }


    private fun getString(it: Int): String? {
        return context?.getString(it)
    }


    abstract fun initUI()


    open fun createDialog(context: Context?, view: View?): Dialog? {

        val alertBuilder = context?.let { AlertDialog.Builder(it) }

        alertBuilder?.setView(view)

        dialog = alertBuilder?.create()

        return dialog
    }

    open fun setTitle(title: String?) {
        dialog?.setTitle(title)
    }

    open fun setTitle(title: Int?) {
        title?.let { dialog?.setTitle(it) }
    }


    open fun createView(context: Context?): View? {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), layoutRes, null, false)
//        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return binding.root
    }

    fun show() {
        if (dialog?.isShowing == true) return

        dialog?.show()
    }

    fun dismissDialog() {
        dialog?.dismiss()
    }


    fun hideKeyboard() {
        if (dialog!!.currentFocus != null) {
            val inputManager: InputMethodManager =
                context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputManager.hideSoftInputFromWindow(
                dialog!!.currentFocus!!.windowToken,
                InputMethodManager.HIDE_NOT_ALWAYS
            )
        }
    }


    open fun showDialogLoading() {
        getDialogLoadingObj()?.showLoading()
    }

    open fun hideDialogLoading() {
        getDialogLoadingObj()?.hideLoading()

    }


    open fun showSuccessMsgDialog(message: String?) {
        if (message == null) return

        try {
            getDialogAlertObj()?.showSuccessMsg(message)
        } catch (ex: Exception) {
        }

    }

    open fun showSuccessMsgDialog(message: String?, onYesClick: () -> Unit) {
        if (message == null) return

        try {
            getDialogAlertObj()?.showSuccessMsg(message, onYesClick = onYesClick)
        } catch (ex: Exception) {
        }


    }


    open fun showErrorMsgDialog(message: String?) {
        if (message == null) return

        try {
            getDialogAlertObj()?.showErrorMsg(message)
        } catch (ex: Exception) {
        }


    }

    open fun showWarningMsgDialog(message: String?) {
        if (message == null) return

        try {
            getDialogAlertObj()?.showWarningMsg(message)
        } catch (ex: Exception) {
        }


    }

    open fun showConfirmMessagDialog(message: String?, yesAction: () -> Unit) {
        if (message == null) return


        try {
            getDialogAlertObj()?.showConfirmationMsg(message, object : ConfirmHandler {
                override fun onConfirmed() {
                    yesAction.invoke()
                }
            })

        } catch (ex: Exception) {
        }


    }

    open fun showConfirmMessagDialog(
        message: String?,
        yesAction: () -> Unit,
        onCancelClick: () -> Unit
    ) {
        if (message == null) return

        try {
            getDialogAlertObj()?.showConfirmationMsg(message, object : ConfirmHandler {
                override fun onConfirmed() {
                    yesAction.invoke()
                }
            }, onDismissHandel = onCancelClick)

        } catch (ex: Exception) {
        }
    }


    open fun wrapingLoading(root: ViewGroup?) {
        getWrapLoadingObj()?.addLoadingView(root)
    }

    open fun wrapinError(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (() -> Unit)? = null
    ) {

        getWrapErrorObj()?.addErrorView(root, msg, object : OnRetryClick {
            override fun onRetry() {
                onRetryClick?.invoke()
            }

        })


    }

    open fun wrapinEmptyData(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (() -> Unit)? = null
    ) {

        if (msg == null)
            getWrapEmptyObj()?.addEmptyView(root)
        else
            getWrapEmptyObj()?.addEmptyView(root, msg)

    }


    private fun getDialogLoadingObj(): IDialogLoading? {
        if (dialogLoading == null)
            dialogLoading = createDialogLoading(context)

        return dialogLoading
    }

    private fun getDialogAlertObj(): IDialogAlert? {
        if (dialogAlert == null)
            dialogAlert = createDialogAlert(context)

        return dialogAlert
    }


    private fun getWrapLoadingObj(): IWrapLoading? {
        if (wrapLoading == null)
            wrapLoading = createWrapLoading(context)

        return wrapLoading
    }


    private fun getWrapErrorObj(): IWrapError? {
        if (wrapError == null)
            wrapError = createWrapError(context)

        return wrapError
    }

    private fun getWrapEmptyObj(): IWrapEmptyData? {
        if (wrapEmptyData == null)
            wrapEmptyData = createWrapEmptyData(context)

        return wrapEmptyData
    }


    open fun createDialogLoading(context: Context?): IDialogLoading? {
        return context?.let { DefaultDialogLoading(it) }
    }

    open fun createDialogAlert(context: Context?): IDialogAlert? {

        context ?: return null

        return DefaultDialogAlert(
            context,
            okString?.let { getString(it) } ?: "ok",
            yesString?.let { getString(it) } ?: "Yes",
            noString?.let { getString(it) } ?: "No")
    }


    open fun createWrapLoading(context: Context?): IWrapLoading? {
        context ?: return null
        return DefaultWrapLoading(context)
    }

    open fun createWrapError(context: Context?): IWrapError? {

        context ?: return null

        return DefaultWrapError(context)


    }

    open fun createWrapEmptyData(context: Context?): IWrapEmptyData? {
        context ?: return null
        return DefaultWrapEmptyData(context)
    }
}