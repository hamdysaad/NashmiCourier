package base.shgardi.basestructure.base.authentication.config

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.base.FlavorType
import base.shgardi.basestructure.databinding.ActivityChangeConfigBinding
import base.shgardi.basestructure.utils.reLaunchApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChangeConfigActivity : AppBaseActivity<ActivityChangeConfigBinding>() {

    companion object {
        fun start(context: Activity) {
            context.startActivity(Intent(context, ChangeConfigActivity::class.java))
        }
    }

    @Inject
    lateinit var debugEnvPrefs: DebugEnvPrefs

    override val layoutRes: Int
        get() = R.layout.activity_change_config

    override fun initUI(savedInstanceState: Bundle?) {

        initSelected()

        binding.btnConfirm.setOnClickListener {

            var ft = FlavorType.DEV.value

            if (binding.rbDev.isChecked) ft = FlavorType.DEV.value


            if (binding.rbStage.isChecked) ft = FlavorType.STAGING.value

            if (binding.rbLive.isChecked) ft = FlavorType.PROD.value


            debugEnvPrefs.setDebugEnv(ft)

            reLaunchApp(this)
        }
    }


    fun initSelected() {
        when (debugEnvPrefs.getFlavorEnv()) {
            FlavorType.DEV.value -> binding.rbDev.isChecked = true
            FlavorType.STAGING.value -> binding.rbStage.isChecked = true
            FlavorType.PROD.value -> binding.rbLive.isChecked = true
        }
    }
}