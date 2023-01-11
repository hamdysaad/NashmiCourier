package base.shgardi.basestructure.notify_func.testNotificationsFragment

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentTestNotificationsBinding
import base.shgardi.basestructure.intercom.startIntercom
import base.shgardi.basestructure.utils.HmsGmsUtil
import com.google.android.gms.common.GoogleApiAvailability
import com.huawei.hms.api.HuaweiApiAvailability
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TestNotificationsFragment : BaseFragment<FragmentTestNotificationsBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_test_notifications


    val viewModel by viewModels<TestNotificationViewModel>()


    var testNotificationAdapter: TestNotificationsAdapter? = null

    override fun initUI(savedInstanceState: Bundle?) {

        doTest()
        binding.btnTest.setOnClickListener {
            doTest()
        }

        binding.btnReportProblem.setOnClickListener {
            startIntercom()
        }

        testNotificationAdapter = TestNotificationsAdapter(requireContext()) {
            when (it) {
                is TestNotificationType.DontDisturbMode -> {
                    val notificationManager =
                        requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                            && !notificationManager.isNotificationPolicyAccessGranted
                        ) {
                            val intent = Intent(
                                Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
                            )
                            startActivity(intent)
                        }
                    } catch (e: Exception) {

                    }
                }
                TestNotificationType.TokenRegistration -> {
                }
                TestNotificationType.TestNotification -> {
                    viewModel.handleItems(requireContext())
                }
                TestNotificationType.GooglePlayService -> {

                    try {
                        if (HmsGmsUtil.isHmsAvailable(requireContext())) {
                            val instance = HuaweiApiAvailability.getInstance()
                            val status = instance.isHuaweiMobileServicesAvailable(requireContext())
                            if (instance.isUserResolvableError(status))
                                instance.getErrorDialog(requireActivity(), status, 2404).show()
                        } else {
                            val instance = GoogleApiAvailability.getInstance()
                            val status = instance.isGooglePlayServicesAvailable(requireActivity())
                            if (instance.isUserResolvableError(status))
                                instance.getErrorDialog(requireActivity(), status, 2404)?.show();
                        }
                    } catch (e: Exception) {

                    }

                }
                TestNotificationType.DeviceSettings -> {
                    startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
                    )
                }
                TestNotificationType.BatteryOptimization -> {
                    startActivity(
                        Intent().apply {
                            action = Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                        })
                }
            }
        }

        binding.rvTestNotifications.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(requireContext())
            adapter = testNotificationAdapter
        }

        viewModel.dummyListLD.observe(viewLifecycleOwner, Observer {
            testNotificationAdapter?.updateItems(it as MutableList<TestNotificationCustomItem>)
        })

        viewModel.statusPassed.observe(viewLifecycleOwner, Observer {
            when (it.status) {
                Status.SUCCESS -> {
                    if (it.data == false) {
                        binding.tvMainTitle.text = getString(R.string.retry_after_solving_issues)
                        binding.mainIv.setImageDrawable(requireContext().getDrawable(R.drawable.ic_notification_failed_yellow))
                    } else {
                        binding.mainIv.setImageDrawable(requireContext().getDrawable(R.drawable.icon_material_check_circle))
                        binding.tvMainTitle.text = getString(R.string.test_notification_success)

                    }
                }
                Status.LOADING -> {
                    binding.tvMainTitle.text = getString(R.string.testing)
                }
                else -> {
                }
            }


            binding.btnTest.isEnabled = it.status != Status.LOADING
            binding.mainProgressBar.isVisible = it.status == Status.LOADING
            binding.mainIv.isVisible = it.status != Status.LOADING

        })

    }

    override fun onResume() {
        super.onResume()
        doTest()
    }


    fun doTest() {
        viewModel.setDummyItems(context)
        viewModel.handleItems(requireContext())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        setFragResult()
    }

    private fun setFragResult() {
        setFragmentResult(
            "testNotification",
            bundleOf("notificationStatus" to (viewModel.statusPassed.value?.data ?: false))
        )
    }

}

