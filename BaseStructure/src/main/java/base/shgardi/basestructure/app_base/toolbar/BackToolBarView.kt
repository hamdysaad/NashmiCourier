package base.shgardi.basestructure.app_base.toolbar

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.BackToolbarLayoutBinding

object BackToolBarView {


    fun create(
        context: Context?,
        startIcon: Int?,
        endIcon: Int?,
        titleIcon: Int?,
        title: String?,
        titleBold: Boolean
    ): BackToolbarLayoutBinding? {

        val toolbarLayoutBings = DataBindingUtil.inflate<BackToolbarLayoutBinding>(
            LayoutInflater.from(context),
            R.layout.back_toolbar_layout,
            null,
            false
        )

        toolbarLayoutBings?.setStartIcon(
            startIcon?.let {
                context?.let { it1 ->
                    ContextCompat.getDrawable(
                        it1, it
                    )
                }
            })

        toolbarLayoutBings?.setEndIcon(
            endIcon?.let {
                context?.let { it1 ->
                    ContextCompat.getDrawable(
                        it1, it
                    )
                }
            })

        toolbarLayoutBings?.setTitleIcon(
            titleIcon?.let {
                context?.let { it1 ->
                    ContextCompat.getDrawable(
                        it1, it
                    )
                }
            })

        toolbarLayoutBings?.title = title
        if (titleBold)
            toolbarLayoutBings.titleTV.setTypeface(
                null,
                Typeface.BOLD
            )

        return toolbarLayoutBings
    }


}