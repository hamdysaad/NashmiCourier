package com.mnasat.nashmi.courier.presentation.generalwebview

import android.content.pm.ActivityInfo
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.view.Window
import android.webkit.*
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import base.shgardi.basestructure.app_base.toolbar.BackToolbarActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityWebView2Binding
import com.mnasat.nashmi.courier.databinding.WebviewPolicyBinding
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.activity_web_view2.*
import kotlinx.android.synthetic.main.webview_policy.*
import timber.log.Timber

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

class WebViewActivity2 : BackToolbarActivity<ActivityWebView2Binding>() {
    override val layoutRes: Int
        get() = R.layout.activity_web_view2

   // lateinit var fullScreen : View

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun initUI(savedInstanceState: Bundle?) {
        showDialogLoading()
        //get data from previous activity url and title
        //val url: String? = intent.getStringExtra("URL")
       // val title: String? = intent.getStringExtra("TITLE")

        //set title
        this.title = getString(R.string.pouch)

//        wv_pouch.settings.javaScriptEnabled = true
//        wv_pouch.settings.allowFileAccess = false
//        wv_pouch.settings.domStorageEnabled = true
//        wv_pouch.settings.useWideViewPort = true
//        wv_pouch.settings.loadWithOverviewMode = true
//
//        wv_pouch.loadUrl("about:blank")
//        url?.let { wv_pouch.loadUrl(it) }
//
//        wv_pouch.webViewClient = object : WebViewClient() {
//            override fun onPageFinished(view: WebView?, url: String?) {
//                super.onPageFinished(view, url)
//                hideDialogLoading()
//            }
//
//            override fun onReceivedError(
//                view: WebView?,
//                request: WebResourceRequest?,
//                error: WebResourceError?
//            ) {
//                super.onReceivedError(view, request, error)
//                Timber.d(error.toString())
//            }
//        }
//        wv_pouch.webChromeClient = object : WebChromeClient(){
//            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
//                super.onShowCustomView(view, callback)
//
//                if (view is FrameLayout){
//                    fullScreen = view
//                    full_screen_container.addView(fullScreen)
//                    full_screen_container.visibility = View.VISIBLE
//                    main_contain.visibility = View.GONE
//                    btn_apply_here.visibility = View.GONE
//                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
//
//                }
//            }
//
//            override fun onHideCustomView() {
//                super.onHideCustomView()
//                full_screen_container.removeView(fullScreen)
//                full_screen_container.visibility = View.GONE
//                main_contain.visibility = View.VISIBLE
//                btn_apply_here.visibility = View.VISIBLE
//                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
//            }
//        }

        binding?.ivWebView?.setOnClickListener {
            ClickUtills.canClick {
                if (NetworkingUtils.isNetworkConnected){
                    openWebViewActivity(VIDEO_SHGARDI_POUCH,
                        getString(R.string.pouch),
                    activity = this)
                }
            }
        }

        binding?.btnApplyHere?.setOnClickListener {
            ClickUtills.canClick {
                if (getAppLanguage() == "en-US")
                {
                    openWebViewActivity(OPEN_EN_APPLY_POUCH, getString(R.string.apply_pouch), this)
                }else
                {
                    openWebViewActivity(OPEN_AR_APPLY_POUCH, getString(R.string.apply_pouch), this)
                }
            }
        }


    }

}