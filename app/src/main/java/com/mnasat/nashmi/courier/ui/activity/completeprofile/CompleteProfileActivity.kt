//package com.mnasat.nashmi.courier.ui.activity.completeprofile
//
//import android.app.Activity
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.os.Bundle
//import android.util.Log
//import android.util.Patterns
//import android.widget.ImageView
//import android.widget.Toast
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import base.shgardi.basestructure.App_base.auth.Auth
//import base.shgardi.basestructure.base.authentication.completeProfile.model.regions.RegionResponse
//import com.appizona.yehiahd.fastsave.FastSave
//import com.daimajia.androidanimations.library.Techniques
//import com.daimajia.androidanimations.library.YoYo
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.data.User
//import com.mnasat.nashmi.courier.ui.activity.PendingActivity
//import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
//import com.mnasat.nashmi.courier.ui.activity.auth.create_password.CreatePasswordActivity
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
//import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
//import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivityViewModel
//import com.mnasat.nashmi.courier.ui.dialogs.RegionsCustomDialog
//import com.mnasat.nashmi.courier.utilis.*
//import kotlinx.android.synthetic.main.activity_complete_profile.*
//import kotlinx.android.synthetic.main.toolbar_signup.*
//import org.koin.android.ext.android.inject
//import org.koin.androidx.viewmodel.ext.android.viewModel
//import pl.aprilapps.easyphotopicker.DefaultCallback
//import pl.aprilapps.easyphotopicker.EasyImage
//import pl.tajchert.nammu.Nammu
//import java.io.File
//import java.io.FileNotFoundException
//
//class CompleteProfileActivity : BaseActivity(), RegionsCustomDialog.RegionsListener {
//
//    val auth by inject<Auth>()
//
//    override fun regionCities(regionObject: RegionResponse, position: Int, type: Int) {
//        if (type == 1) {
//            tvRegion.text = regionObject.name
//            regionId = regionObject.id
//            citiesList = regionObject.cities
//            user.areaId = regionId
//            tvCity.text = ""
//            user.cityId = 0
//
//        } else {
//            tvCity.text = regionObject.name
//            cityId = regionObject.id
//            user.cityId = cityId
//        }
//    }
//
//
//    val TAG = CompleteProfileActivity::class.java.simpleName
//    var user: User = User()
//    var type: Int = 0
//
//    var isPhotoIdSelected = false
//    var isPhotoLicenseSelected = false
//    var isProfilePhotoSelected = false
//
//    private var bitmap: Bitmap? = null
//    var base64Image: String = ""
//    var base64ImageId: String = ""
//    var isSuccess = false
//    var regionList: List<RegionResponse>? = null
//    var cityId = 0
//    var regionId = 0
//    var citiesList: List<RegionResponse>? = null
//
//
//    val mainActivityViewModel: MainActivityViewModel by viewModel()
//    private lateinit var viewModel: SplashActivityViewModel
//    private lateinit var authViewModel: AuthViewModel
//    private lateinit var model: CompleteProfileViewModel
//
//
//    private var phoneNumber: String? = ""
//
//    lateinit var userDetails: User
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_complete_profile)
//        Nammu.init(this)
//
//
//
//        userDetails = PrefsUtils.getUserInfo(this)
//
//        model = ViewModelProviders.of(this).get(CompleteProfileViewModel::class.java)
//        viewModel = ViewModelProviders.of(this).get(SplashActivityViewModel::class.java)
//        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)
//
//
//        val intent = intent
//        if (intent.getStringExtra(USER_PHONE_NUMBER) != null)
//            phoneNumber = intent.getStringExtra(USER_PHONE_NUMBER)
//
//        askForWriteToExternalStoragePermission(this)
//
//        EasyImage.configuration(this)
//                .setImagesFolderName("Nashmi images")
//                .setCopyTakenPhotosToPublicGalleryAppFolder(true)
//                .setCopyPickedImagesToPublicGalleryAppFolder(true)
//                .setAllowMultiplePickInGallery(true)
//
//
//        if (NetworkingUtils.isNetworkConnected)
//            model.getRegions()
//        model.regionListResponse.observe(this, Observer {
//            if (it != null)
//                regionList = it
//        })
//
//
//        model.state.observe(this, Observer<String> {
//            if (it == STATUS_SUCCESS) {
//                if (NetworkingUtils.isNetworkConnected) {
////                    mainActivityViewModel.getUser()
//                    authViewModel.checkHasPassword()
//                }
//                isSuccess = true
//                Toast.makeText(this, getString(R.string.save_user_info_successfully), Toast.LENGTH_SHORT).show()
//
//
//                //Hereeeeeeeeeee
//                observeDriverHasPassword()
////                observeDriverActivationStatus()
//            }
//        })
//
//        model.message.observe(this, Observer<String> {
//            if (!isSuccess)
//                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
//        })
//
//        ivBack.setOnClickListener { finish() }
//        btn_finish_profile.setOnClickListener {
//            //check Validation
//            if (!validate()) {
//                return@setOnClickListener
//            }
//            model.callUserCompleteProfile(user = user)
//            Log.d(TAG, user.nationalId)
//        }
//
//
//        iv_profile_picture.setOnClickListener {
//            type = 1
//            openPickupImageDialog(this)
//        }
//
//        ivIdPhoto.setOnClickListener {
//            type = 2
//            openPickupImageDialog(this)
//        }
//
//        ivLicencePhoto.setOnClickListener {
//            type = 3
//            openPickupImageDialog(this)
//        }
//
//
//        regionContainer.setOnClickListener {
//            val dialog = RegionsCustomDialog()
//            if (regionList != null)
//                dialog.showRegionDialog(regionList!!, this@CompleteProfileActivity, 1, this@CompleteProfileActivity)
//        }
//
//
//        cityContainer.setOnClickListener {
//            val dialog = RegionsCustomDialog()
//            if (citiesList != null)
//                dialog.showRegionDialog(citiesList!!, this@CompleteProfileActivity, 2, this@CompleteProfileActivity)
//            else
//                showErrorToast(this@CompleteProfileActivity, getString(R.string.please_select_region))
//        }
//    }
//
//
//    private fun observeDriverHasPassword() {
//        authViewModel.checkHasPasswordLiveData.observe(this, Observer {
//            if (it?.response == null) return@Observer
//
//            if (it.response!!.hasPassword!! && user.enteredPassword) {
//                mainActivityViewModel.getUser()
//                observeDriverActivationStatus()
//            } else {
//                startActivity(Intent(this, CreatePasswordActivity::class.java)
//                        .putExtra(USER_PHONE_NUMBER, phoneNumber))
//            }
//
//        })
//    }
//
//    private fun observeDriverActivationStatus() {
//        viewModel.getDriverActivationState().observe(this, Observer { driverStatusResponse ->
//            if (driverStatusResponse != null) {
//
//                val isActivated = driverStatusResponse.response.isActivated
//                val isSuspended = driverStatusResponse.response.isSuspended
//
//                NashmiApplication.accessToken = driverStatusResponse!!.response.access_token
//                NashmiApplication.refreshToken = driverStatusResponse.response.refreshToken
//                FastSave.getInstance().saveString(USER_ACCESS_TOKEN, driverStatusResponse?.response.access_token)
//                FastSave.getInstance().saveString(REFRESH_TOKEN, driverStatusResponse.response.refreshToken)
//
//                //Save Access token
//                auth.saveAuthData(auth.getAuthData()?.also {
//                    it.accessToken = driverStatusResponse?.response.access_token
//                    it.refreshToken = driverStatusResponse?.response.refreshToken
//                })
//
//
//                val userAccessToken = auth.getAccessToken()
//
//                if (!userAccessToken.isNullOrEmpty()) {
//                    if (isActivated && !isSuspended) {
//                        val intent = Intent(this, MainActivity::class.java)
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
//                        startActivity(intent)
//                    } else if (isSuspended || !isActivated) {
//                        startActivity(Intent(this, PendingActivity::class.java))
//                        this.finish()
//                    }
//                } else {
//                    startActivity(Intent(this, SplashActivity::class.java))
//                    finish()
//                }
//            }
//        })
//    }
//
//    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        Nammu.onRequestPermissionsResult(requestCode, permissions, grantResults)
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int,
//                                  data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        if (resultCode == Activity.RESULT_OK) {
//            if (requestCode == RC_OPEN_GALLERY) {
//                try {
//                    val mimeType = getMimeType(baseContext, data)
//                    if (mimeType != null) {
//                        if (mimeType.contains("image")) {
//                            try {
//                                bitmap = getImageFromGallery(this, data)
//                                if (bitmap != null) {
//                                    base64Image = encodeToBase64(bitmap!!, Bitmap.CompressFormat.JPEG, 10)
//                                }
//
//                                when (type) {
//                                    1 -> {
//                                        isProfilePhotoSelected = true
//                                        iv_profile_picture.setImageBitmap(bitmap)
//                                        user.profilePicture = base64Image
//
//                                    }
//                                    2 -> {
//                                        isPhotoIdSelected = true
//                                        ivIdPhoto.scaleType = ImageView.ScaleType.FIT_XY
//                                        ivIdPhoto.setImageBitmap(bitmap)
//                                        user.nationalIdPicture = base64Image
//                                    }
//                                    3 -> {
//                                        isPhotoLicenseSelected = true
//                                        ivLicencePhoto.scaleType = ImageView.ScaleType.FIT_XY
//                                        ivLicencePhoto.setImageBitmap(bitmap)
//                                        user.licenseNumberPicture = base64Image
//                                    }
//                                }
//                            } catch (e: ArrayIndexOutOfBoundsException) {
//                                e.printStackTrace()
//                            } catch (e: RuntimeException) {
//                                e.printStackTrace()
//                            } catch (e: FileNotFoundException) {
//                                e.printStackTrace()
//                            }
//
//                        } else {
//                            Toast.makeText(this@CompleteProfileActivity, "Invalid format", Toast.LENGTH_SHORT).show()
//                        }
//                    } else {
//                        Toast.makeText(this@CompleteProfileActivity, "Invalid format", Toast.LENGTH_SHORT).show()
//                    }
//                } catch (e: IllegalStateException) {
//                    e.printStackTrace()
//                }
//
//            } else {
//                EasyImage.handleActivityResult(requestCode, resultCode, data, this, object : DefaultCallback() {
//                    override fun onImagePickerError(e: Exception?, source: EasyImage.ImageSource?, type: Int) {
//                        //Some error handling
//                        e!!.printStackTrace()
//                    }
//
//                    override fun onImagesPicked(imageFiles: List<File>, source: EasyImage.ImageSource, easyImageType: Int) {
//
//                        val bitmap = BitmapFactory.decodeFile(imageFiles[0].absolutePath)
//                        if (bitmap != null) {
//                            base64ImageId = encodeToBase64(bitmap, Bitmap.CompressFormat.JPEG, 10)
//                        }
//                        when (type) {
//
//                            1 -> {
//                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
//                                    isProfilePhotoSelected = true
//                                    user.profilePicture = base64ImageId
//                                    iv_profile_picture.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
//                                }
//                            }
//                            2 -> {
//
//                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
//                                    isPhotoIdSelected = true
//                                    user.nationalIdPicture = base64ImageId
//                                    ivIdPhoto.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
//                                }
//                            }
//                            3 -> {
//
//                                if (imageFiles[0].absoluteFile != null && imageFiles[0].absoluteFile.length() > 0) {
//                                    isPhotoLicenseSelected = true
//                                    user.nationalIdPicture = base64ImageId
//                                    ivLicencePhoto.setImageBitmap(BitmapFactory.decodeFile(imageFiles[0].absolutePath))
//                                }
//                            }
//                        }
//                    }
//
//                    override fun onCanceled(source: EasyImage.ImageSource?, type: Int) {
//                        //Cancel handling, you might wanna remove taken photo if it was canceled
//                        if (source == EasyImage.ImageSource.CAMERA_IMAGE) {
//                            val photoFile = EasyImage.lastlyTakenButCanceledPhoto(this@CompleteProfileActivity)
//                            photoFile?.delete()
//                        }
//                    }
//                })
//            }
//        }
//    }
//
//    private fun validate(): Boolean {
//
//        //check InternetConnection
//        if (!isInternetConnected(this)) {
//            showErrorToast(this, getString(R.string.no_internet_connection))
//            return false
//        }
//
//        //check is fullname is empty
//        if (et_full_name.text.toString() == "") {
//            et_full_name.error = getString(R.string.name_is_required)
//            return false
//        }
//
//        //check is fullname is less than minimum
//        if (et_full_name.text!!.trim().length < 3) {
//            et_full_name.error = getString(R.string.enter_minimum_3_letters)
//            return false
//        }
//
//        if (et_full_name.text!!.trim().length > 50) {
//            et_full_name.error = getString(R.string.maximum_50_letter)
//            return false
//        }
//
//        if (et_email.text.toString().trim().isEmpty()) {
//            et_email.error = getString(R.string.mail_address_required)
//            return false
//        }
//
//        // check email is entered but not valid
//        if (!Patterns.EMAIL_ADDRESS.matcher(et_email.text.toString()).matches()) {
//            et_email.error = getString(R.string.enter_valid_mail)
//            return false
//        }
//
//        if (et_idNumber.text.toString().trim() == "") {
//            et_idNumber.error = getString(R.string.id_number_is_required)
//            return false
//        }
//
//        if (et_idNumber.text.toString().trim().length < 10) {
//            et_idNumber.error = getString(R.string.enter_minimum_10_letters)
//            return false
//        }
//
//
//
//        iv_profile_picture.isDrawingCacheEnabled = true
//        ivIdPhoto.isDrawingCacheEnabled = true
//        ivLicencePhoto.isDrawingCacheEnabled = true
//
//
//
//        if (!isProfilePhotoSelected) {
//            YoYo.with(Techniques.Shake).duration(500).playOn(cardview_profile_picture)
//            scrollViewCompleteProfile.scrollTo(0, cardview_profile_picture.top)
//            Toast.makeText(this, getString(R.string.please_select_image), Toast.LENGTH_SHORT).show()
//            return false
//        }
//
//        if (!this.isPhotoIdSelected) {
//            YoYo.with(Techniques.Shake).duration(500).playOn(ivIdPhoto)
//            Toast.makeText(this, getString(R.string.please_select_image), Toast.LENGTH_SHORT).show()
//            return false
//        }
//        if (!this.isPhotoLicenseSelected) {
//            YoYo.with(Techniques.Shake).duration(500).playOn(ivLicencePhoto)
//            Toast.makeText(this, getString(R.string.please_select_image), Toast.LENGTH_SHORT).show()
//            return false
//        }
//
//
//        //check if token not found
//        if (auth.getAccessToken() == "") {
//            Toast.makeText(this, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
//            return false
//        }
//
//        if (regionId == 0) {
//            Toast.makeText(this, getString(R.string.select_region), Toast.LENGTH_SHORT).show()
//            return false
//        }
//
//        if (cityId == 0) {
//            Toast.makeText(this, getString(R.string.select_city), Toast.LENGTH_SHORT).show()
//            return false
//        }
//        //collect data and save it in user object
//        user.name = et_full_name.text.toString().trim()
//        user.email = et_email.text.toString().trim()
////        user.token = getTokenFromsharedPreference(context = baseContext)
//        user.token = auth.getAccessToken() ?: ""
//        user.gender = if (radioMale.isChecked) GENDER_MALE else GENDER_FEMALE
//        user.nationalId = et_idNumber.text.toString().trim()
//
//        return true
//    }
//
//    override fun onBackPressed() {
//        doToast(this, getString(R.string.please_complete_your_profile))
//        return
//    }
//
//
//}
//
//
