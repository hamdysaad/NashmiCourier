package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.stepfinal

import android.os.Bundle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentCourierProfileFinalStepBinding
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.CourierCompleteProfileStepsBaseFragment
import base.shgardi.basestructure.utils.ClickUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CourierProfileFinalStepFragment :
    CourierCompleteProfileStepsBaseFragment<FragmentCourierProfileFinalStepBinding>(),
    CourierProfileFinalStepInterface {
    override val layoutRes: Int
        get() = R.layout.fragment_courier_profile_final_step

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this
    }

    override val step: Int
        get() = 3

    override fun onBtnConfirmClicked() {
        ClickUtils.canClick {
            completeProfileViewModel.completeProfile()
        }
    }

    override fun onBtnBackClicked() {
        ClickUtils.canClick {
            findNavController().popBackStack()
        }
    }
}