package com.mnasat.nashmi.courier.presentation.generalwebview


import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import base.shgardi.basestructure.databinding.WebviewPolicyBinding
import com.mnasat.nashmi.courier.R
import com.shgardi.basecore.presentation.bases.toolbar.BackToolbarActivity
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

@AndroidEntryPoint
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
        this.toolBarTitle = title


        binding.wvPolicy.settings.javaScriptEnabled = true
        binding.wvPolicy.settings.allowFileAccess = false
        binding.wvPolicy.settings.domStorageEnabled = true

        //load url
        binding.wvPolicy.loadUrl("about:blank");// Avoid the default error interface
        url?.let { binding.wvPolicy.loadUrl(it) }

        binding.wvPolicy.webViewClient = object : WebViewClient() {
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