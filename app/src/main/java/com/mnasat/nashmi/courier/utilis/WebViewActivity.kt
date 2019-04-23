package com.mnasat.nashmi.courier.utilis


import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.support.v7.app.AppCompatActivity
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.webview_policy.*
import android.view.MenuItem
import android.view.View
import kotlinx.android.synthetic.main.custom_toolbar.*

/**
 * Desc : Activity represent custom WebView Open in the app
 * purpose : Open WebView in Same App
 * para : String URL
 *        String TiTle
 */

class WebViewActivity : AppCompatActivity(),View.OnClickListener {
    override fun onClick(v: View?) {
        when(v?.id){
            R.id.ib_menu_main_fragment -> finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.webview_policy)

        //get data from previous activity url and title
        val url:String = intent.getStringExtra("URL")
        val title:String = intent.getStringExtra("TITLE")


        //set title
        tvCustomToolbarText.text = title

        ib_notification_main.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this,R.drawable.ic_back))
        ib_menu_main_fragment.setOnClickListener(this)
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