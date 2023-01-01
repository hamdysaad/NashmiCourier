package base.shgardi.basestructure.presentation.reviews.user

import android.view.LayoutInflater
import androidx.databinding.BindingAdapter
import base.shgardi.basestructure.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

@BindingAdapter("base:setupUserTags")
fun setupTags(chipGp: ChipGroup, tags: List<String>) {
    chipGp.removeAllViews()
    tags.forEach {
        val chip = LayoutInflater.from(chipGp.context)
            .inflate(R.layout.user_chip_rate_dimmed, chipGp, false) as Chip
        chip.text = it
        chipGp.addView(chip)
    }
}