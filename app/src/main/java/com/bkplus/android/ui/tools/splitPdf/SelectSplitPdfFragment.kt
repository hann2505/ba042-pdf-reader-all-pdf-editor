package com.bkplus.android.ui.tools.splitPdf

import androidx.fragment.app.viewModels
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPdfBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelectSplitPdfFragment : BaseFragment<FragmentSelectPdfBinding, SplitPdfViewModel>() {
    override val viewModel: SplitPdfViewModel by viewModels()
    override val layoutId = R.layout.fragment_select_pdf


}