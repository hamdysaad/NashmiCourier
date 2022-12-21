package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1.regionsdialog

import android.annotation.SuppressLint
import android.content.Context
import android.view.*
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.City
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import base.shgardi.basestructure.databinding.DialogFinalRegionsBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

object SelectRegionDialog {


    fun showDialog(
        context: Context,
        regions: List<Region>,
        callback: ((Pair<Region, City>) -> Unit) = {}
    ) {

        val binding = DialogFinalRegionsBinding.inflate(
            LayoutInflater.from(context),
            null,
            false
        )

        val dialog = BottomSheetDialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)


        val areasAdapter = AreasAdapter(regions) { area ->
            binding.ivBackDialog.visibility = View.VISIBLE
            @SuppressLint("SetTextI18n")
            binding.tvSelectedRegion.text = "${context.getString(R.string.ksa)}, ${area.name},"
            val citiesAdapter = CitiesAdapter(area.cities ?: emptyList()) { city ->
                dialog.dismiss()
                callback.invoke(Pair(area, city))
            }
            binding.rvRegions.adapter = citiesAdapter
        }

        binding.rvRegions.layoutManager = LinearLayoutManager(context)

        binding.ivBackDialog.setOnClickListener {
            binding.rvRegions.adapter = areasAdapter
            binding.tvSelectedRegion.text = context.getString(R.string.ksa)
            binding.ivBackDialog.visibility = View.GONE
        }

        binding.rvRegions.adapter = areasAdapter

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (!dialog.isShowing)
            dialog.show()
    }

}
