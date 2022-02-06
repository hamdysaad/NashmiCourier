package com.mnasat.nashmi.courier.presentation.generalwebview


import android.annotation.SuppressLint
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import base.shgardi.basestructure.App_base.toolbar.BackToolbarActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.WebviewPolicyBinding
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import kotlinx.android.synthetic.main.main_toolbar.*
import kotlinx.android.synthetic.main.webview_policy.*
import timber.log.Timber

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

class WebViewActivity : BackToolbarActivity<WebviewPolicyBinding>() {


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override val layoutRes: Int
        get() = R.layout.webview_policy

    override fun initUI(savedInstanceState: Bundle?) {
        showDialogLoading()
        //get data from previous activity url and title
        val url: String? = intent.getStringExtra("URL")
        val title: String? = intent.getStringExtra("TITLE")

        //set title
        this.title = title


        wv_policy.settings.javaScriptEnabled = true
        wv_policy.settings.allowFileAccess = false
        wv_policy.settings.domStorageEnabled = true

        //load url
        wv_policy.loadUrl("about:blank");// Avoid the default error interface
        url?.let { wv_policy!!.loadUrl(it) }

        wv_policy.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                hideDialogLoading()
            }

            override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                Timber.d(error.toString())
            }
        }
    }


}