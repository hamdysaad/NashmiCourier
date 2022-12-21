package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step3

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.File

@Parcelize
data class CourierProfileThirdStepRequest(
    var idFile: File? = null,
    var photoWithIdFile: File? = null
): Parcelable