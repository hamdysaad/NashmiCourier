package base.shgardi.basestructure.app_base.attachments

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import base.shgardi.basestructure.app_base.attachments.models.AttachmentModel
import java.io.File


abstract class BaseAttachment {


    constructor(
        fragment: Fragment?,
        isMulti: Boolean = false,
        onAttachmentSelectedListener: OnAttachmentSelectedListener? = null
    ) {

        this.fragment = fragment

        this.onAttachmentSelectedListener = onAttachmentSelectedListener
        this.isMulti = isMulti
        this.context = fragment?.context
        this.activity = fragment?.activity


        requestPermissionLauncher =
            fragment?.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
                map.forEach {
                    if (!it.value) {
                        return@registerForActivityResult
                    }
                }

                dispatchIntent()
            }

        startForResult =
            fragment?.registerForActivityResult(StartActivityForResult()) { result: ActivityResult ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val intent = result.data
                    // Handle the Intent
                    onActivityResultCallBack(intent)
                }
            }

    }

    constructor(
        activity: AppCompatActivity?,
        isMulti: Boolean = false,
        onAttachmentSelectedListener: OnAttachmentSelectedListener? = null
    ) {

        this.isMulti = isMulti
        this.onAttachmentSelectedListener = onAttachmentSelectedListener
        this.context = activity
        this.activity = activity

        requestPermissionLauncher =
            activity?.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
                map.forEach {
                    if (!it.value) {
                        return@registerForActivityResult
                    }
                }
                dispatchIntent()
            }

        startForResult =
            activity?.registerForActivityResult(StartActivityForResult()) { result: ActivityResult ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val intent = result.data
                    // Handle the Intent
                    onActivityResultCallBack(intent)
                }
            }

    }

    protected var activity: FragmentActivity? = null
    protected var fragment: Fragment? = null
    protected var context: Context? = null
    protected var onAttachmentSelectedListener: OnAttachmentSelectedListener? = null
    protected var isMulti: Boolean = false
    protected var requestPermissionLauncher: ActivityResultLauncher<Array<String>?>? = null
    protected var startForResult: ActivityResultLauncher<Intent>? = null


    val filesPathes: ArrayList<String> = ArrayList()

    private val permissions = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES
        )
    } else {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
    }


    fun openSAF() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (checkPermision()) {
                dispatchIntent()
            } else
                requestPermision()
        } else {
            dispatchIntent()
        }
    }

    protected open fun dispatchIntent() {

        try {

            val intent = createIntent() ?: return

            if (isMulti)
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)

            startForResult?.launch(intent)

        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
            Log.e("tag", "No activity can handle picking a file. Showing alternatives.")
        }
    }

    abstract fun createIntent(): Intent?


    @RequiresApi(Build.VERSION_CODES.M)
    open fun requestPermision() {
        requestPermissionLauncher?.launch(permissions)
    }


    private fun isPermissionGranted(context: Context): Boolean {
        return getRequiredPermission(context).none {
            !isPermissionGranted(context, it)
        }
    }

    private fun isPermissionGranted(context: Context, permission: String): Boolean {
        val selfPermission = checkSelfPermission(context, permission)
        return selfPermission == PackageManager.PERMISSION_GRANTED
    }

    private fun getRequiredPermission(context: Context): Array<String> {
        return permissions.filter {
            !isPermissionInManifest(context, it)
        }.toTypedArray()
    }


    private fun isPermissionInManifest(context: Context, permission: String): Boolean {
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val permissions = packageInfo.requestedPermissions

        if (permissions.isNullOrEmpty())
            return false

        for (perm in permissions) {
            if (perm == permission)
                return true
        }

        return false
    }

    open fun checkPermision(): Boolean {
        return context?.let { isPermissionGranted(it) } == true
    }

    private fun openIntent() {
        // ACTION_OPEN_DOCUMENT is the intent to choose a file via the system's file
        // browser.
        val intent = Intent().apply {

            action = Intent.ACTION_GET_CONTENT //To open images

            addCategory(Intent.CATEGORY_OPENABLE)

            type = "*/*"

        }
    }

    /*GET Attachmodels */
    private fun getAttachmentsFromIntent(intent: Intent?): List<AttachmentModel?> {

        val pathList = ArrayList<AttachmentModel?>()

        context ?: return pathList

        try {
            if (intent?.clipData != null) {

                val count = intent.clipData?.itemCount ?: 0

                for (i in 0 until count) {
                    val fileUri = intent.clipData?.getItemAt(i)?.uri

                    if (fileUri != null) {
                        val filePath: String? = FileUtils.getPath(context!!, fileUri, intent)
                        val filename: String? = FileUtils.getFileName(context!!, fileUri)

                        pathList.add(
                            AttachmentModel(filePath?.let { File(it) })
                        )
                    }
                }

            } else if (intent?.getData() != null) {
                val fileUri = intent.data
                if (fileUri != null) {

                    val filePath: String? = FileUtils.getPath(context!!, fileUri, intent)
                    val filename: String? = FileUtils.getFileName(context!!, fileUri)
                    pathList.add(
                        AttachmentModel(filePath?.let { File(it) })
                    )
                }
            }

        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

        return pathList

    }

    open fun onActivityResultCallBack(intent: Intent?) {
        val attachments = getAttachmentsFromIntent(intent)
        onAttachmentSelectedListener?.onAttachmentsSelected(attachments)
    }

    companion object {
        const val REQUEST_READ_STORAGE: Int = 0x1A
        const val TAG = "AttachFragment"
    }

}

