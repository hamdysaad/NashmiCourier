package com.mnasat.nashmi.courier.newest_login.fragments

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.View
import base.shgardi.basestructure.base.BaseFragment
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.base.authentication.completeProfile.dialog.SelectGenderDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentCompleteProfileBinding
import com.mnasat.nashmi.courier.newest_login.AuthNavigationListener
import com.mnasat.nashmi.courier.utilis.GENDER_FEMALE
import com.mnasat.nashmi.courier.utilis.GENDER_MALE
import com.mnasat.nashmi.courier.utilis.ImageHandlerSelection
import com.mnasat.nashmi.courier.utilis.doToast

class CompleteProfileFragment : BaseFragment<FragmentCompleteProfileBinding>() {
    private var mListener: AuthNavigationListener? = null

    private var imageHandlerSelection: ImageHandlerSelection? = null
    var gender: String? = null
    var user: User = User()
    override val layoutRes: Int
        get() = R.layout.fragment_complete_profile

    override fun initUI(savedInstanceState: Bundle?) {
        binding.completeProfileFragment = this@CompleteProfileFragment
        binding.gender = gender

        setOnClickHandlers()

        imageHandlerSelection = ImageHandlerSelection(this, binding.ivProfilePicture, {
            user.profilePicturePath = imageHandlerSelection?.getSelectedImageBase64()
        })

    }


    private fun setOnClickHandlers() {
        binding.onWidgetClicked = View.OnClickListener {
            when (it.id) {
                R.id.layout_change_picture -> {
                    imageHandlerSelection?.openPickupImageDialog()
                }
            }
        }
    }


    private fun validate(): Boolean {

        //check is fullname is empty
        if (binding.etFullName.text?.toString().isNullOrEmpty()) {
            binding.etFullName.error = getString(R.string.name_is_required)
            return false
        }

        //check is fullname is less than minimum
        if (binding.etFullName.text?.length ?: 0 < 3) {
            binding.etFullName.error = getString(R.string.enter_minimum_3_letters)
            return false
        }


        if (binding.etFullName.text?.matches("[A-Za-z ]*".toRegex()) == false) {
            binding.etFullName.error = getString(R.string.only_letters_allowed)
            doToast(requireContext(), getString(R.string.only_letters_allowed))
            binding.etFullName.requestFocus()
            return false
        }

        // check email is entered but not valid
        if (!binding.etEmail.text?.toString().isNullOrEmpty() && !Patterns.EMAIL_ADDRESS.matcher(binding.etEmail.text.toString()).matches()) {
            binding.etEmail.error = getString(R.string.enter_valid_mail)
            return false
        }

        if (gender == null) {
            doToast(requireContext(), getString(R.string.choose_your_gender))
            return false
        }
        //collect data and save it in user object
        user.name = binding.etFullName.text?.toString()

        if (binding.etEmail.text?.toString()?.isNotEmpty() == true)
            user.email = binding.etEmail.text?.toString()

        user.gender = gender

        return true
    }

    fun showGenderDialog() {
        SelectGenderDialog.showDialog(requireContext(), object : SelectGenderDialog.GenderSelectionListener {
            override fun onChooseMale() {
                gender = GENDER_MALE
                binding.tvGenderType.text = getString(R.string.male)
            }

            override fun onChooseFemale() {
                gender = GENDER_FEMALE
                binding.tvGenderType.text = getString(R.string.female)

            }

        }, gender)
    }
    fun showRegionsDialog() {

        // todo
        SelectGenderDialog.showDialog(requireContext(), object : SelectGenderDialog.GenderSelectionListener {
            override fun onChooseMale() {
                gender = GENDER_MALE
                binding.tvGenderType.text = getString(R.string.male)
            }

            override fun onChooseFemale() {
                gender = GENDER_FEMALE
                binding.tvGenderType.text = getString(R.string.female)

            }

        }, gender)
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is AuthNavigationListener) {
            mListener = context
        }
    }

    fun validateAndNavigate() {
       /* if (!validate())
            return*/

        mListener?.onNavigate()
    }

}