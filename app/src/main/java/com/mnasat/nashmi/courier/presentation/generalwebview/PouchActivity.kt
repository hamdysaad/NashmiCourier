package com.mnasat.nashmi.courier.presentation.generalwebview

import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import app.shgardi.generalconfig.GeneralConfigSingle

import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityPouchBinding
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import com.mnasat.nashmi.courier.presentation.utiles.openWebViewActivity
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.presentation.bases.toolbar.BackToolbarActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PouchActivity : BackToolbarActivity<ActivityPouchBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_pouch

    @Inject
    lateinit var profilePref: ProfilePref

    @Inject
    lateinit var generalConfigSingle: GeneralConfigSingle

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
        //set title
        this.toolBarTitle = getString(R.string.pouch)
        val url = generalConfigSingle.getGeneralConfigModel().getPouchVideoUrl()
        val urlForm = generalConfigSingle.getGeneralConfigModel().getApplyPouchUrlForm()
        val urlFormAr = generalConfigSingle.getGeneralConfigModel().getApplyPouchUrlFormAr()
        binding.ivWebView.setOnClickListener {
            ClickUtills.canClick {

                if (url.isNullOrEmpty()) {
                    ToastUtils.showErrorToast(this, getString(R.string.the_video_not_available_now))
                    return@canClick
                }

                val uri = Uri.parse(url)
                val vid = uri.getQueryParameter("v")

                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(
                        "https://www.youtube.com/embed/$vid",
                        getString(R.string.pouch),
                        activity = this
                    )
                }
            }
        }

        binding?.btnApplyHere?.setOnClickListener {

            ClickUtills.canClick {

                if (urlForm.isNullOrEmpty() || urlFormAr.isNullOrEmpty()) {
                    ToastUtils.showErrorToast(this, getString(R.string.cant_apply_now))
                    return@canClick
                }

                val req = profilePref.getUserInfo().id
                val myUri = Uri.parse(urlForm)
                    .buildUpon()
                    .appendQueryParameter("userId", req)
                    .build()
                val myUriAr = Uri.parse(urlFormAr)
                    .buildUpon()
                    .appendQueryParameter("userId", req)
                    .build()


                if (NetworkingUtils.isNetworkConnected) {
                    if (getAppLanguage() == "en-US") {
                        openWebViewActivity(myUri.toString(), getString(R.string.apply_pouch), this)
                    }
                    if (getAppLanguage() == "ar-SA") {
                        openWebViewActivity(
                            myUriAr.toString(),
                            getString(R.string.apply_pouch),
                            this
                        )
                    }
                }

            }
        }
    }

}