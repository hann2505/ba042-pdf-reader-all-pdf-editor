package com.bkplus.android.ui.tools.mergeToPdf

import androidx.fragment.app.viewModels
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.mergeToPdf.viewmodel.MergePdfViewModel
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentMergePdfBinding

class MergeToPdfFragment : BaseFragment<FragmentMergePdfBinding, MergePdfViewModel>() {
    override val viewModel: MergePdfViewModel by viewModels()
    override val layoutId = R.layout.fragment_merge_pdf
}