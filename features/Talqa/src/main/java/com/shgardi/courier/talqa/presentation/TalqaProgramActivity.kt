package com.shgardi.courier.talqa.presentation

import android.os.Bundle
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.courier.talqa.R
import com.shgardi.courier.talqa.databinding.ActivityTalqaProgramBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TalqaProgramActivity : BaseActivity<ActivityTalqaProgramBinding>(){
    override val layoutRes: Int
        get() = R.layout.activity_talqa_program

    override fun initUI(savedInstanceState: Bundle?) {

    }
}