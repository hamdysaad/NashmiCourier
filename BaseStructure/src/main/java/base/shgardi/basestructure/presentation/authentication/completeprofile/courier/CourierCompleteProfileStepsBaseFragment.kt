package base.shgardi.basestructure.presentation.authentication.completeprofile.courier

import androidx.appcompat.widget.AppCompatImageView
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavController
import androidx.navigation.Navigation
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import com.bumptech.glide.Glide
import java.io.File

abstract class CourierCompleteProfileStepsBaseFragment<V : ViewDataBinding> :
    BaseAuthenticationFragment<V>() {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.CreateProfile

    abstract val step: Int

    protected val completeProfileViewModel: CourierCompleteProfileViewModel by activityViewModels()

    override fun onStart() {
        super.onStart()
        completeProfileViewModel.setStep(step)
    }

    fun requireMainNavController(): NavController {
        return Navigation.findNavController(requireActivity(), R.id.fragmentContainerView2)
    }

    fun loadImageFile(view: AppCompatImageView, imageFile: File) {
        Glide.with(requireContext()).load(imageFile).into(view)
    }

}