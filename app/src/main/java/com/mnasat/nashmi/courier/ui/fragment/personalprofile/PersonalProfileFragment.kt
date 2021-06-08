//package com.mnasat.nashmi.courier.ui.fragment.personalprofile
//
//
//import android.content.Context
//import android.content.Intent
//import android.graphics.Bitmap
//import android.os.Bundle
//import android.text.Editable
//import android.text.TextWatcher
//import android.util.Log
//import android.util.Patterns
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.Toast
//import androidx.activity.addCallback
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import base.shgardi.basestructure.App_base.auth.Auth
//import base.shgardi.basestructure.base.authentication.ProfilePref
//import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneActivity
//import base.shgardi.basestructure.base.authentication.completeProfile.User
//import base.shgardi.basestructure.utils.ImageHandlerSelection
//import com.appizona.yehiahd.fastsave.FastSave
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
//import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
//import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
//import com.mnasat.nashmi.courier.presentation.authentications.AuthViewModel
//import com.mnasat.nashmi.courier.presentation.base.BaseFragment
//import com.mnasat.nashmi.courier.presentation.MainActivity
//import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
//import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
//import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
//import com.mnasat.nashmi.courier.ui.dialogs.ChangePasswordCustomDialog
//import com.mnasat.nashmi.courier.utilis.*
//import kotlinx.android.synthetic.main.fragment_personal_profile.*
//import kotlinx.android.synthetic.main.fragment_personal_profile.view.*
//import org.koin.android.ext.android.inject
//import org.koin.androidx.viewmodel.ext.android.viewModel
//import timber.log.Timber
//
//
//class PersonalProfileFragment : BaseFragment(), View.OnClickListener {
//    val profilePref by inject<ProfilePref>()
//
//
//    val auth by inject<Auth>()
//
//    val model: MainActivityViewModel by viewModel()
//
//
//    override fun onClick(v: View?) {
//        when (v) {
//            phoneNumberContainer -> {
//                startActivity(Intent(requireActivity(), ChangePhoneActivity::class.java))
//            }
//
//            passwordContainer -> {
//                dialog.showDialog(requireActivity(), object : ChangePasswordCustomDialog.ChangePasswordListener {
//                    override fun onChangePasswordDialogListener(changePasswordModel: ChangeUserPasswordModel) {
//                        authViewModel.changePassword(changePasswordModel)
//                    }
//
//                })
//            }
//        }
//    }
//
//
//    private var type: Int = 0
//    var user: User = User()
//    lateinit var rootView: View
//    val dialog = ChangePasswordCustomDialog()
//
//    private var imageHandlerProfile: ImageHandlerSelection? = null
//    private var imageHandlerProfile: ImageHandlerSelection? = null
//
//
//    //observables
//    var editedName: String = ""
//    var editedEmail: String = ""
//    private var editedGender: String = ""
//    private var mListener: OnPersonalProfileInteractionListener? = null
//    private lateinit var authViewModel: AuthViewModel
//    private val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
//    private var bitmap: Bitmap? = null
//    var base64Image: String = ""
//
//    var profileImage: String? = null
//    var nationIdImage: String? = null
//    var liscenceNumberImage: String? = null
//
//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
//                              savedInstanceState: Bundle?): View? {
//        rootView = inflater.inflate(R.layout.fragment_personal_profile, container, false)
//        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)
//
//        val model: PersonalProfileViewModel = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)
//
//        rootView.btn_save_profile_edits.setOnClickListener {
//            if (!NetworkingUtils.isNetworkConnected)
//                return@setOnClickListener
//
//            if (!MainActivity.isOrderFinished) {
//                showErrorToast(requireActivity(), getString(R.string.you_have_running_order))
//                return@setOnClickListener
//            }
//
//            if (validate(rootView)) {
//
//                profileInfo.fullName = rootView.et_full_name_personal_profile.text.toString().trim()
//                profileInfo.email = rootView.et_email_personal_profile.text.toString()
//                profileInfo.gender = if (rootView.radioMale.isChecked) GENDER_MALE else GENDER_FEMALE
//
//                if (profileImage != null)
//                    profileInfo.profilePicture = profileImage ?: ""
//
//                if (nationIdImage != null) {
//                    profileInfo.nationalIdImageUrl = nationIdImage ?: ""
//                }
//                if (liscenceNumberImage != null) {
//                    profileInfo.licenseNumberPicture = liscenceNumberImage ?: ""
//                }
//
//                if (rootView.et_idNumber.text!!.isNotEmpty())
//                    profileInfo.nationalId = et_idNumber.text.toString()
//                //save in backend
//                model.updateUser(profileInfo)
//
//                doToast(this.requireContext(), getString(R.string.updating_your_info))
//
//
//                disableConfirmButton()
//
//
//                hideKeyboardFromFragment(requireContext(), rootView)
//            }
//        }
//
//        model.completeProfileResponse.observe(viewLifecycleOwner, Observer {
//
//            doToast(this.requireContext(), getString(R.string.save_user_info_successfully))
//            (activity as MainActivity).navController!!.popBackStack()
//            (activity as MainActivity).navController!!.navigate(R.id.personalProfileFragment)
//
//
//            if (it == null || it.response == null) return@Observer
//
//            auth.saveAuthData(auth.getAuthData().apply {
//                this?.accessToken = it.response.accessToken
//                this?.refreshToken = it.response.refreshToken
//            })
//            Log.d("TestingImage", "fragment observeCompleteProfile before" + user.profilePicturePath)
//
//            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.accessToken)
//            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
//            //Save Access token
//            auth.saveAuthData(auth.getAuthData()?.also { auth ->
//                auth.accessToken = it.response.accessToken
//                auth.refreshToken = it.response.refreshToken
//            })
//
//            getProfile()
//            Log.d("TestingImage", "fragment observeCompleteProfile after" + user.profilePicturePath)
//
//
//        })
//
//        model.failureMessage.observe(viewLifecycleOwner, Observer {
//            Toast.makeText(context, getString(R.string.server_failure_message).plus(R.string.new_line).plus(it), Toast.LENGTH_LONG).show()
//        })
//
//        return rootView
//    }
//
//    private fun disableConfirmButton() {
//        rootView.btn_save_profile_edits.isEnabled = false
//        rootView.btn_save_profile_edits.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
//    }
//
//
//    private fun observeChangePasswordLiveData() {
//        authViewModel.changePasswordLiveData.observe(viewLifecycleOwner, Observer {
//            if (it?.response == null) return@Observer
//
//            dialog.dismissDialog()
//
//            checkDriverState(it)
//            //show password changed dialog
//        })
//
//    }
//
//    private fun observeErrorMessage() {
//        authViewModel.errorMessageLiveData.observe(viewLifecycleOwner, Observer {
//            //if (it == null) return@Observer
//            Toast.makeText(activity, getString(R.string.old_password_is_long), Toast.LENGTH_SHORT).show()
//        })
//    }
//
//    private fun checkDriverState(it: ChangePasswordResponse) {
//
//        val userAccessToken = it.response!!.accessToken
//        val refreshToken = it.response!!.refreshToken
//
//        AuthCustomDialog().showDialog(requireActivity(), CHANGE_PASSWORD)
//
//        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
//        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)
//
//        //Save Access token
//        auth.saveAuthData(auth.getAuthData()?.also {
//            it.accessToken = userAccessToken
//            it.refreshToken = refreshToken
//        })
//
//
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        rootView.layoutDirection = setAppViewDirection()
//
//        actions()
//
//        getProfile()
//        Log.d("TestingImage", "fragment onViewCreated" + user.profilePicturePath)
//
//        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
//            (activity as MainActivity).navController!!.popBackStack()
//            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
//        })
//
//        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")
//
//        phoneNumberContainer.setOnClickListener(this)
//        passwordContainer.setOnClickListener(this)
//
//        observeChangePasswordLiveData()
//        observeErrorMessage()
//
//
//        imageHandlerProfile = ImageHandlerSelection(fragment = this, imageView = rootView.iv_profile, onImageSelectedCallback = {
//            enableConfirmButton()
//            Timber.e("TestingImage  ${it?.file}")
//            when (type) {
//                1 -> {
//                    setImage(imageHandlerProfile?.getSelectedImagePath(), rootView.iv_profile, requireContext())
//                    profileImage = imageHandlerProfile?.getSelectedImageBase64() ?: ""
//                    user.profilePicturePath = profileImage ?: ""
//                    user.profilePictureUrl = profileImage ?: ""
//                }
//                2 -> {
//                    rootView.ivIdPhoto.scaleType = ImageView.ScaleType.FIT_XY
//                    setImage(imageHandlerProfile?.getSelectedImagePath(), rootView.ivIdPhoto, requireContext())
//                    nationIdImage = imageHandlerProfile?.getSelectedImageBase64() ?: ""
//                    user.nationalIdImageUrl = nationIdImage ?: ""
//                }
//                3 -> {
//                    rootView.ivLicencePhoto.scaleType = ImageView.ScaleType.FIT_XY
//                    setImage(imageHandlerProfile?.getSelectedImagePath(), rootView.ivLicencePhoto, requireContext())
//                    liscenceNumberImage = imageHandlerProfile?.getSelectedImageBase64()
//                    user.licenseNumberPicture = liscenceNumberImage ?: ""
//                }
//            }
//        })
//
//
//    }
//
//    private fun getProfile() {
//        if (user.name?.isEmpty() == true || user.email?.isEmpty() == true || user.gender?.isEmpty() == true ||
//                user.profilePictureUrl?.isEmpty() == true || user.nationalId?.isEmpty() == true) {
//            model.getUser()
//            model.profileInfo.observe(viewLifecycleOwner, Observer {
//                saveLocal(it)
//                updateUI(it)
//            })
//        } else {
//            updateUIFromLocale()
//        }
//
//    }
//
//    private fun saveLocal(it: ProfileResponse.ProfileInfo?) {
//        profilePref.setUserInfo(profilePref.getUserInfo().apply {
//            name = it?.fullName
//            email = it?.email
//            gender = it?.gender
//            profilePictureUrl = it?.profilePictureUrl
//            nationalId = it?.nationalId
//        })
//        mListener?.onPersonalProfileFragmentInteraction(user)
//
//
//    }
//
//    private fun updateUI(it: ProfileResponse.ProfileInfo) {
//        rootView.et_full_name_personal_profile.setText(it.fullName)
//        rootView.et_email_personal_profile.setText(it.email)
//        rootView.etPhoneNumber.setText(it.phoneNumber)
//        if (it.gender == GENDER_MALE)
//            rootView.radioMale.isChecked = true
//        else
//            rootView.radioFemale.isChecked = true
//        setImage(it.profilePictureUrl, rootView.iv_profile, context = this.requireContext())
//        setImage(identityURL.plus(it.nationalIdImageUrl), rootView.ivIdPhoto, context = this.requireContext())
//        setImage(it.licenseNumberPicture, rootView.ivLicencePhoto, context = this.requireContext())
//
//        if (it.nationalId.isEmpty() || it.nationalId.length > 10) {
//            doToast(requireActivity(), requireActivity().getString(R.string.update_national_id))
//            rootView.et_idNumber.setText("")
//
//        } else {
//            rootView.et_idNumber.setText(it.nationalId.toString())
//        }
////        if(it.nationalId.isNotEmpty()){
////            doToast(requireActivity(), it.nationalId.toString())
////            rootView.etNationalId_personal_profile.visibility = View.GONE
////            rootView.textView512.visibility = View.GONE
////        }else {
////            rootView.etNationalId_personal_profile.visibility = View.VISIBLE
////            rootView.textView512.visibility = View.VISIBLE
////        }
//
//    }
//
//    private fun updateUIFromLocale() {
//
//        rootView.et_full_name_personal_profile.setText(user.name)
//        rootView.et_email_personal_profile.setText(user.email)
//        if (user.gender == GENDER_MALE)
//            rootView.radioMale.isChecked = true
//        else
//            rootView.radioFemale.isChecked = true
//        setImage(user.profilePictureUrl, rootView.iv_profile, context = this.requireContext())
//
////        if(it.nationalId.isNotEmpty()){
////            doToast(requireActivity(), it.nationalId.toString())
////            rootView.etNationalId_personal_profile.visibility = View.GONE
////            rootView.textView512.visibility = View.GONE
////        }else {
////            rootView.etNationalId_personal_profile.visibility = View.VISIBLE
////            rootView.textView512.visibility = View.VISIBLE
////        }
//
//    }
//
//
//    override fun onResume() {
//        super.onResume()
//        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")
//        (activity as MainActivity).setToolbarTitle(getString(R.string.personal_profile))
//        user = profilePref.getUserInfo()
//        rootView.etPhoneNumber.setText(user.phoneNumber)
//    }
//
//
//    private fun enableConfirmButton() {
//        rootView.btn_save_profile_edits.isEnabled = true
//        rootView.btn_save_profile_edits.setBackgroundResource(R.drawable.btn_confirm_active_bg)
//    }
//
//
//    private fun validate(rootView: View): Boolean {
//
//        //check InternetConnection
//        if (!NetworkingUtils.isNetworkConnected) {
//            requireActivity().startActivity(Intent(activity, NoInternetConnection::class.java))
//            return false
//        }
//
//        //check is fullname is empty
//        if (rootView.et_full_name_personal_profile.text.toString() == "") {
//            rootView.et_full_name_personal_profile.error = getString(R.string.name_is_required)
//            return false
//        }
//
//        //check is fullname is less than minimum
//        if (rootView.et_full_name_personal_profile.text!!.trim().length < 3) {
//            rootView.et_full_name_personal_profile.error = getString(R.string.enter_minimum_3_letters)
//            return false
//        }
//
//        if (rootView.et_full_name_personal_profile.text!!.trim().length > 50) {
//            rootView.et_full_name_personal_profile.error = getString(R.string.maximum_50_letter)
//            return false
//        }
//
//
//        //check is national ID is less than minimum
//        if (rootView.et_idNumber.text!!.trim().length < 10) {
//            rootView.et_idNumber.error = getString(R.string.enter_minimum_10_letters)
//            return false
//        }
//
//
//        // check email is entered but not valid
//        val emailStr: String = rootView.et_email_personal_profile.text.toString()
//        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
//            rootView.et_email_personal_profile.error = getString(R.string.enter_valid_mail)
//            return false
//        }
//
//
//        //check if accessToken not found
//        if (auth.getAccessToken() == "") {
//            Toast.makeText(context, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
//            return false
//        }
//
//        return true
//    }
//
//
//    private fun actions() {
//        rootView.iv_select_view.setOnClickListener {
//            type = 1
//            imageHandlerProfile?.openPickupImageDialog()
//        }
//
//
//        rootView.ivIdPhoto.setOnClickListener {
//            type = 2
//            imageHandlerProfile?.openPickupImageDialog()
//        }
//
//        rootView.ivLicencePhoto.setOnClickListener {
//            type = 3
//            imageHandlerProfile?.openPickupImageDialog()
//        }
//
//
//        rootView.et_full_name_personal_profile.addTextChangedListener(object : TextWatcher {
//
//            override fun afterTextChanged(s: Editable) {}
//
//            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//                if (user.name == s.toString()) {
//                    disableConfirmButton()
//                } else {
//                    enableConfirmButton()
//                }
//
//            }
//        })
//
//        rootView.et_email_personal_profile.addTextChangedListener(object : TextWatcher {
//
//            override fun afterTextChanged(s: Editable) {}
//
//            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//                if (user.email == s.toString()) {
//                    disableConfirmButton()
//                } else {
//                    enableConfirmButton()
//                }
//
//            }
//        })
//
//        rootView.radiogroup_gender_personal_profile.setOnCheckedChangeListener { group, checkedId ->
//
//            if (user.gender == if (rootView.radioMale.isChecked) GENDER_MALE else GENDER_FEMALE)
//                disableConfirmButton()
//            else
//                enableConfirmButton()
//
//        }
//
//        rootView.et_idNumber.addTextChangedListener(object : TextWatcher {
//
//            override fun afterTextChanged(s: Editable) {}
//
//            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//            }
//
//            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//                if (user.nationalId == s.toString()) {
//                    disableConfirmButton()
//                } else {
//                    enableConfirmButton()
//                }
//
//            }
//        })
//
//
//    }
//
//    fun isSameData(): Boolean {
//        return (user.name == editedName && user.email == editedEmail && user.gender == editedGender)
//    }
//
//
//    override fun onAttach(context: Context) {
//        super.onAttach(context)
//        if (context is OnPersonalProfileInteractionListener) {
//            mListener = context
//        } else {
//            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
//        }
//    }
//
//    override fun onDetach() {
//        super.onDetach()
//        mListener = null
//    }
//
//    interface OnPersonalProfileInteractionListener {
//        fun onPersonalProfileFragmentInteraction(user: User)
//    }
//}
