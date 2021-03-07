package com.mnasat.nashmi.courier.ui.fragment.personalprofile


import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.changePhone.ChangePhoneActivity
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentPersonalProfileNewBinding
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.ui.dialogs.AuthCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.ChangePasswordCustomDialog
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_personal_profile.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


class NewPersonalProfileFragment : base.shgardi.basestructure.base.BaseFragment<FragmentPersonalProfileNewBinding>(), View.OnClickListener {
    val profilePref by inject<ProfilePref>()

    val auth by inject<Auth>()

    val model: MainActivityViewModel by viewModel()

    val shouldEdit = false

    override fun onClick(v: View?) {
        when (v) {
            phoneNumberContainer -> {
                startActivity(Intent(requireActivity(), ChangePhoneActivity::class.java))
            }

            passwordContainer -> {
                dialog.showDialog(requireActivity(), object : ChangePasswordCustomDialog.ChangePasswordListener {
                    override fun onChangePasswordDialogListener(changePasswordModel: ChangeUserPasswordModel) {
                        authViewModel.changePassword(changePasswordModel)
                    }

                })
            }
        }
    }


    private var type: Int = 0
    var user: User = User()
    val dialog = ChangePasswordCustomDialog()

    private var imageHandlerSelection: ImageHandlerSelection? = null


    //observables
    var editedName: String = ""
    var editedEmail: String = ""
    private var editedGender: String = ""
    private var mListener: OnPersonalProfileInteractionListener? = null
    private lateinit var authViewModel: AuthViewModel
    private val profileInfo: ProfileResponse.ProfileInfo = ProfileResponse().ProfileInfo()
    private var bitmap: Bitmap? = null
    var base64Image: String = ""

    var profileImage: String? = null
    var nationIdImage: String? = null
    var liscenceNumberImage: String? = null


    private fun disableConfirmButton() {
        binding.btnConfirmChanges.isEnabled = false
        binding.btnConfirmChanges.setBackgroundResource(R.drawable.btn_confirm_inactive_bg)
    }


    private fun observeChangePasswordLiveData() {
        authViewModel.changePasswordLiveData.observe(viewLifecycleOwner, Observer {
            if (it?.response == null) return@Observer

            dialog.dismissDialog()

            checkDriverState(it)
            //show password changed dialog
        })

    }

    private fun observeErrorMessage() {
        authViewModel.errorMessageLiveData.observe(viewLifecycleOwner, Observer {
            //if (it == null) return@Observer
            Toast.makeText(activity, getString(R.string.old_password_is_long), Toast.LENGTH_SHORT).show()
        })
    }

    private fun checkDriverState(it: ChangePasswordResponse) {

        val userAccessToken = it.response!!.accessToken
        val refreshToken = it.response!!.refreshToken

        AuthCustomDialog().showDialog(requireActivity(), CHANGE_PASSWORD)

        FastSave.getInstance().saveString(USER_ACCESS_TOKEN, userAccessToken)
        FastSave.getInstance().saveString(REFRESH_TOKEN, refreshToken)

        //Save Access token
        auth.saveAuthData(auth.getAuthData()?.also {
            it.accessToken = userAccessToken
            it.refreshToken = refreshToken
        })


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


    }

    private fun getProfile() {
        if (user.name?.isEmpty() == true || user.email?.isEmpty() == true || user.gender?.isEmpty() == true ||
                user.profilePictureUrl?.isEmpty() == true || user.nationalId?.isEmpty() == true) {
            model.getUser()
            model.profileInfo.observe(viewLifecycleOwner, Observer {
                saveLocal(it)
                updateUI(it)
            })
        } else {
            updateUIFromLocale()
        }

    }

    private fun saveLocal(it: ProfileResponse.ProfileInfo?) {
        profilePref.setUserInfo(profilePref.getUserInfo().apply {
            name = it?.fullName
            email = it?.email
            gender = it?.gender
            profilePictureUrl = it?.profilePictureUrl
            nationalId = it?.nationalId
        })
        mListener?.onPersonalProfileFragmentInteraction(user)


    }

    private fun updateUI(it: ProfileResponse.ProfileInfo) {
        binding.etFullName.setText(it.fullName)
        binding.etEmail.setText(it.email)
        binding.tvPhoneNumberChange.setText(it.phoneNumber)
        binding.tvGenderType.text = it.gender
        binding.tvIdNumber.setText(it.nationalId)

        //todo login add licence no in profilePrefs
        binding.tvLicenceNo.setText(it.nationalId)

        setImage(it.profilePictureUrl, binding.ivProfilePicture, context = this.requireContext())

        binding.tvIdNumber.setText(it.nationalId.toString())


    }

    private fun updateUIFromLocale() {

        binding.etFullName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.tvPhoneNumberChange.setText(user.phoneNumber)
        binding.tvGenderType.text = user.gender
        binding.tvIdNumber.setText(user.nationalId)

        //todo login add licence no in profilePrefs
        binding.tvLicenceNo.setText(user.nationalId)

        setImage(user.profilePictureUrl, binding.ivProfilePicture, context = this.requireContext())

        binding.tvIdNumber.setText(user.nationalId.toString())
    }


    override fun onResume() {
        super.onResume()
        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")
        (activity as MainActivity).setToolbarTitle(getString(R.string.personal_profile))
        user = profilePref.getUserInfo()
        binding.tvPhoneNumberChange.setText(user.phoneNumber)
    }


    private fun enableConfirmButton() {
        binding.btnConfirmChanges.isEnabled = true
        binding.btnConfirmChanges.setBackgroundResource(R.drawable.btn_confirm_active_bg)
    }


    private fun validate(): Boolean {

        //check InternetConnection
        if (!NetworkingUtils.isNetworkConnected) {
            requireActivity().startActivity(Intent(activity, NoInternetConnection::class.java))
            return false
        }

        //check is fullname is empty
        if (binding.etFullName.text.toString() == "") {
            binding.etFullName.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (binding.etFullName.text!!.trim().length < 3) {
            binding.etFullName.error = getString(R.string.enter_minimum_3_letters)
            return false
        }

        if (binding.etFullName.text!!.trim().length > 50) {
            binding.etFullName.error = getString(R.string.maximum_50_letter)
            return false
        }


        //check is national ID is less than minimum
        if (binding.tvIdNumber.text!!.trim().length < 10) {
            binding.tvIdNumber.error = getString(R.string.enter_minimum_10_letters)
            return false
        }


        // check email is entered but not valid
        val emailStr: String = binding.etEmail.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(emailStr).matches() && emailStr != "") {
            binding.etEmail.error = getString(R.string.enter_valid_mail)
            return false
        }


        //check if accessToken not found
        if (auth.getAccessToken() == "") {
            Toast.makeText(context, getString(R.string.toke_not_found), Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }


    private fun actions() {
        binding.layoutChangePicture.setOnClickListener {
            type = 1
            imageHandlerSelection?.openPickupImageDialog()
        }

        binding.etFullName.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (user.name == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })

        binding.etEmail.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (user.email == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })

        binding.clGender.setOnClickListener {
            SelectGenderDialog.showDialog(
                    requireContext(),
                    object : SelectGenderDialog.GenderSelectionListener {
                        override fun onChooseMale() {
                            user.gender = GENDER_MALE
                            binding.tvGenderType.text = getString(R.string.male)

                        }

                        override fun onChooseFemale() {
                            user.gender = GENDER_FEMALE
                            binding.tvGenderType.text = getString(R.string.female)
                        }

                    },
                    user.gender
            )
        }

        binding.tvIdNumber.addTextChangedListener(object : TextWatcher {

            override fun afterTextChanged(s: Editable) {}

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (user.nationalId == s.toString()) {
                    disableConfirmButton()
                } else {
                    enableConfirmButton()
                }

            }
        })


    }

    fun isSameData(): Boolean {
        return (user.name == editedName && user.email == editedEmail && user.gender == editedGender)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnPersonalProfileInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }

    interface OnPersonalProfileInteractionListener {
        fun onPersonalProfileFragmentInteraction(user: User)
    }

    override val layoutRes: Int
        get() = R.layout.fragment_personal_profile_new

    override fun initUI(savedInstanceState: Bundle?) {
        authViewModel = ViewModelProviders.of(this).get(AuthViewModel::class.java)

        val model: PersonalProfileViewModel = ViewModelProviders.of(this).get(PersonalProfileViewModel::class.java)

        binding.btnConfirmChanges.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected)
                return@setOnClickListener

            if (!MainActivity.isOrderFinished) {
                showErrorToast(requireActivity(), getString(R.string.you_have_running_order))
                return@setOnClickListener
            }

            if (validate()) {

                profileInfo.fullName = binding.etFullName.text.toString().trim()
                profileInfo.email = binding.etEmail.text.toString()

                if (binding.tvIdNumber.text.isNotEmpty())
                    profileInfo.nationalId = binding.tvIdNumber.text.toString()
                //save in backend
                model.updateUser(profileInfo)

                doToast(this.requireContext(), getString(R.string.updating_your_info))


                disableConfirmButton()

                hideKeyboard()
            }
        }

        model.completeProfileResponse.observe(viewLifecycleOwner, Observer {

            doToast(this.requireContext(), getString(R.string.save_user_info_successfully))
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.personalProfileFragment)


            if (it == null || it.response == null) return@Observer

            auth.saveAuthData(auth.getAuthData().apply {
                this?.accessToken = it.response.accessToken
                this?.refreshToken = it.response.refreshToken
            })
            Log.d("TestingImage", "fragment observeCompleteProfile before" + user.profilePicturePath)

            FastSave.getInstance().saveString(USER_ACCESS_TOKEN, it.response.accessToken)
            FastSave.getInstance().saveString(REFRESH_TOKEN, it.response.refreshToken)
            //Save Access token
            auth.saveAuthData(auth.getAuthData()?.also { auth ->
                auth.accessToken = it.response.accessToken
                auth.refreshToken = it.response.refreshToken
            })

            getProfile()
            Log.d("TestingImage", "fragment observeCompleteProfile after" + user.profilePicturePath)


        })

        model.failureMessage.observe(viewLifecycleOwner, Observer {
            Toast.makeText(context, getString(R.string.server_failure_message).plus(R.string.new_line).plus(it), Toast.LENGTH_LONG).show()
        })


        binding.root.layoutDirection = setAppViewDirection()

        actions()

        getProfile()
        Log.d("TestingImage", "fragment onViewCreated" + user.profilePicturePath)

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })

        etPhoneNumber.text = FastSave.getInstance().getString(DRIVER_PHONE_NUMBER, "")

        phoneNumberContainer.setOnClickListener(this)
        passwordContainer.setOnClickListener(this)

        observeChangePasswordLiveData()
        observeErrorMessage()


        imageHandlerSelection = ImageHandlerSelection(fragment = this, imageView = binding.ivProfilePicture, multipleSelections = true, onImageSelectedCallback = {
            enableConfirmButton()
            Timber.e("TestingImage  ${it?.file}")
            when (type) {
                1 -> {
                    setImage(imageHandlerSelection?.getSelectedImagePath(), binding.ivProfilePicture, requireContext())
                    profileImage = imageHandlerSelection?.getSelectedImageBase64() ?: ""
                    user.profilePicturePath = profileImage ?: ""
                    user.profilePictureUrl = profileImage ?: ""
                }
                2 -> {
                    rootView.ivIdPhoto.scaleType = ImageView.ScaleType.FIT_XY
                    setImage(imageHandlerSelection?.getSelectedImagePath(), rootView.ivIdPhoto, requireContext())
                    nationIdImage = imageHandlerSelection?.getSelectedImageBase64() ?: ""
                    user.nationalIdImageUrl = nationIdImage ?: ""
                }
                3 -> {
                    rootView.ivLicencePhoto.scaleType = ImageView.ScaleType.FIT_XY
                    setImage(imageHandlerSelection?.getSelectedImagePath(), rootView.ivLicencePhoto, requireContext())
                    liscenceNumberImage = imageHandlerSelection?.getSelectedImageBase64()
                    user.licenseNumberPicture = liscenceNumberImage ?: ""
                }
            }
        })

    }
}
