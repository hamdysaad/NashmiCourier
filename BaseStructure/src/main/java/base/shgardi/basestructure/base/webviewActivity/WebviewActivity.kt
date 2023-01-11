package base.shgardi.basestructure.base.webviewActivity


import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.view.MenuItem
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.WebviewPolicyBinding
import dagger.hilt.android.AndroidEntryPoint


/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

@AndroidEntryPoint
class WebViewActivity : AppCompatActivity() {
    private lateinit var progressBar: ProgressDialog

    private lateinit var binding: WebviewPolicyBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.webview_policy)
        progressBar = ProgressDialog(this)
        progressBar.setMessage(getString(R.string.loading_please_wait))
        progressBar.show()

        //get data from previous activity url and title

        val url: String? = intent.getStringExtra("URL")
        val title: String? = intent.getStringExtra("TITLE")

        //add back button
        try {
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
            supportActionBar!!.title = title
        } catch (e: Exception) {
        }

        //set title
        binding.wvPolicy.settings.javaScriptEnabled = true
        binding.wvPolicy.settings.allowFileAccess = false
        binding.wvPolicy.settings.cacheMode = WebSettings.LOAD_NO_CACHE

        binding.wvPolicy.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                progressBar.dismiss()
            }
        }

        //load url
        if (!url.isNullOrEmpty()) {
            binding.wvPolicy!!.loadUrl(url)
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

    override fun onPause() {
        super.onPause()
        progressBar.dismiss()
    }
}