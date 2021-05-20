package com.mnasat.nashmi.courier.utilis


import android.annotation.SuppressLint
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatActivity
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.webview_policy.*
import android.view.MenuItem
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import kotlinx.android.synthetic.main.custom_toolbar.*
import kotlinx.android.synthetic.main.fragment_chat.*
import kotlinx.android.synthetic.main.layout_chat_voice_record.*
import java.util.*

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

class WebViewActivity : BaseActivity(),View.OnClickListener {
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.ib_menu_main_fragment -> finish()
        }
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.webview_policy)

        showDialogLoading()
        //get data from previous activity url and title
        val url:String? = intent.getStringExtra("URL")
        val title:String?= intent.getStringExtra("TITLE")

        //set title
        tvCustomToolbarText.text = title

        ibNotification.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this,R.drawable.ic_back))

        if (Locale.getDefault().language == "ar") {
            ib_menu_main_fragment.rotationY = 180f
        }

        ib_menu_main_fragment.setOnClickListener(this)

        wv_policy.settings.javaScriptEnabled = true
        wv_policy.settings.allowFileAccess = false
        wv_policy.settings.setAppCacheEnabled(false)
        //load url
        url?.let { wv_policy!!.loadUrl(it) }

        wv_policy.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                hideDialogLoading()
            }

        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }



}