package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step2

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.File

@Parcelize
data class CourierProfileSecondStepRequest(
    var drivingLicenceFile: File? = null,
    var vehicleRegistrationFile: File? = null
): Parcelable