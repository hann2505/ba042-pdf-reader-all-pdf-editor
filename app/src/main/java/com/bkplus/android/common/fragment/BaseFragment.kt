package com.bkplus.android.common.fragment

import androidx.databinding.ViewDataBinding
import com.bkplus.android.common.BaseViewModel

abstract class BaseFragment<DB : ViewDataBinding, VM : BaseViewModel> :
    BaseFragmentNotRequireVM<DB>() {

    protected abstract val viewModel: VM

    override fun setupData() {
        super.setupData()
        viewModel.isLoading.observe(viewLifecycleOwner){
            showHideLoading(it)
        }
    }


}