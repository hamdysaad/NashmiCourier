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
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.defaults.DefaultDialogAlert
import base.shgardi.basestructure.defaults.DefaultDialogLoading
import base.shgardi.basestructure.defaults.DefaultWrapEmptyData
import base.shgardi.basestructure.interfaces.*
import base.shgardi.basestructure.localization.LocaleHelper
import base.shgardi.basestructure.utils.KeyboardUtils
import base.shgardi.basestructure.defaults.DefaultWrapError
import base.shgardi.basestructure.defaults.DefaultWrapLoading

abstract class BaseActivity<T : ViewDataBinding?> : AppCompatActivity() {


    protected var dialogLoading: IDialogLoading? = null
    protected var dialogAlert: IDialogAlert?      = null
    protected var wrapLoading: IWrapLoading?      = null
    protected var wrapError: IWrapError?          = null
    protected var wrapEmptyData: IWrapEmptyData?  = null


    var binding: T? = null

    @get:LayoutRes
    protected abstract val layoutRes: Int

    @get:StringRes
    protected open val okString: Int? = null
    protected open val yesString: Int? = null
    protected open val noString:  Int? = null

    protected abstract fun initUI(savedInstanceState: Bundle?)

    override fun onCreate(savedInstanceState: Bundle?) {
        LocaleHelper.onAttach(this)

        super.onCreate(savedInstanceState)

        init()

        setActivityContentView(this)

        initUI(savedInstanceState)
    }

    open fun setActivityContentView(activity  : AppCompatActivity) {
        binding = DataBindingUtil.setContentView<T>(this , layoutRes)
        binding?.executePendingBindings()
    }

    protected fun inflateLayout(layout : Int): View? {
        return layoutInflater.inflate(
            layout,
            null,
            false)
    }

    open fun init() {
        dialogLoading   = DefaultDialogLoading(this)
        dialogAlert     = DefaultDialogAlert(this , okString?.let { getString(it) } ?: "ok",yesString?.let { getString(it) } ?: "Yes", noString?.let { getString(it) } ?: "No")
        wrapLoading     = DefaultWrapLoading(this)
        wrapError       = DefaultWrapError(this)
        wrapEmptyData   = DefaultWrapEmptyData(this)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        LocaleHelper.onAttach(this)
        super.onConfigurationChanged(newConfig)
    }



    /**
     * Show dialog loading
     */
    open fun showDialogLoading() {
        runOnUiThread {
            dialogLoading?.showLoading()
        }
    }


    /**
     * Hide dialog loading
     */
    open fun hideDialogLoading() {
        runOnUiThread {
            dialogLoading?.hideLoading()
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


    fun addFragment(fragment: Fragment, id: Int, addToBackStack: Boolean) {
        addFragment(supportFragmentManager , fragment , id , addToBackStack)
    }


    //Add Fragment by fragmentManager
    fun addFragment(fragmentManager : FragmentManager,
                    fragment : Fragment,
                    id: Int,
                    addToBackStack: Boolean) {

        val transaction = fragmentManager.beginTransaction()

        transaction.add(id, fragment, fragment.javaClass.simpleName)

        if (addToBackStack)
            transaction.addToBackStack(fragment.javaClass.simpleName)

        transaction.commit()

    }

    fun replaceFragment(fragment: Fragment, id: Int, addToBackStack: Boolean) {
        replaceFragment(supportFragmentManager , fragment , id , addToBackStack)
    }

    fun replaceFragment( fragmentManager : FragmentManager ,
                         fragment: Fragment,
                         id: Int,
                         addToBackStack: Boolean) {

        val transaction = fragmentManager.beginTransaction()


        if (addToBackStack)
            transaction.addToBackStack(fragment.javaClass.canonicalName)

        transaction.replace(id, fragment, fragment.javaClass.canonicalName)
        transaction.commit()
    }

    /**
     * show message dialog
     */
    fun showInfoMsgDialog(message: String?) {
        if(message == null) return

        runOnUiThread { dialogAlert?.showInfoMsg(message) }
    }

    /**
     * show message dialog
     */
    fun showSuccessMsgDialog(message: String?) {
        if(message == null) return
        runOnUiThread { dialogAlert?.showSuccessMsg(message) }
    }
    fun showSuccessMsgDialog(message: String? ,onYesClick:()->Unit) {
        if(message == null) return
        runOnUiThread { dialogAlert?.showSuccessMsg(message,onYesClick = onYesClick) }
    }

    /**
     * show Error message dialog
     */
    fun showErrorMsgDialog(message: String?) {
        if(message == null) return
        runOnUiThread { dialogAlert?.showErrorMsg(message)

        }
    }

    /**
     * show Warning message dialog
     */
    fun showWarningMsgDialog(message: String?) {
        if(message == null) return
        runOnUiThread { dialogAlert?.showWarningMsg(message) }
    }

    /**
     * Show confirm message dialog loading
     */
    fun showConfirmMessagDialog(message: String?, yesAction: () -> Unit) {
        if(message == null) return
        runOnUiThread {
            dialogAlert?.showConfirmationMsg(message, object : ConfirmHandler {
                override fun onConfirmed() {
                    yesAction.invoke()
                }
            })
        }
    }

    fun showConfirmMessagDialog(message: String?, yesAction: () -> Unit ,onCancelClick:()->Unit) {
        if(message == null) return
        runOnUiThread {
            dialogAlert?.showConfirmationMsg(message, object : ConfirmHandler {
                override fun onConfirmed() {
                    yesAction.invoke()
                }
            },onDismissHandel = onCancelClick)
        }
    }


    fun wrapingLoading(root: ViewGroup?) {
        runOnUiThread {
            wrapLoading?.addLoadingView(root)
        }

    }

    fun wrapinError(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (()->Unit)?  = null
    ) {

        runOnUiThread {
            wrapError?.addErrorView(root , msg  , object : OnRetryClick{
                override fun onRetry() {
                    onRetryClick?.invoke()
                }

            })
        }

    }

    fun wrapinEmptyData(
        msg: String? = null,
        root: ViewGroup?,
        onRetryClick: (()->Unit)?  = null
    ) {

        runOnUiThread {

            if(msg == null)
                wrapEmptyData?.addEmptyView(root)
            else wrapEmptyData?.addEmptyView(root , msg)
        }
    }


    fun openDialogFragment(dialogListFragment: BaseDialog<*>) {
        val ft = supportFragmentManager.beginTransaction()
        dialogListFragment.show(ft, "dialog")
    }



}