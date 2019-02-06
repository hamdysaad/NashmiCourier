package com.mnasat.nashmi.courier.utilis


import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.webview_policy.*
import android.view.MenuItem

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

class WebViewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.webview_policy)

        //add back button
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        //get data from previous activity url and title
        val url:String = intent.getStringExtra("URL")
        val title:String = intent.getStringExtra("TITLE")


        //set title
        supportActionBar!!.title=title

        //load url
        wv_policy!!.loadUrl(url)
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