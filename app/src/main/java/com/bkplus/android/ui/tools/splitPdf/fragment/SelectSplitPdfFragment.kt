package com.bkplus.android.ui.tools.splitPdf.fragment

import android.util.Log
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.splash.onboard.OnboardFragmentDirections
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitAdapter
import com.bkplus.android.ui.tools.splitPdf.viewmodel.FileInfoState
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SplitPdfViewModel
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SelectSplitPdfFragment : BaseFragment<FragmentSelectPdfBinding, SplitPdfViewModel>() {
    override val viewModel: SplitPdfViewModel by viewModels()
    override val layoutId = R.layout.fragment_select_pdf

    private val adapter by lazy {
        SplitAdapter()
    }

    override fun setupData() {
        super.setupData()
        viewModel.fetchAllPdfFiles()
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            tvDeselect.gone()
            layoutListItemBottom.gone()
        }
        setupAdapter()
        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnContinue.setOnSingleClickListener {
                findNavControllerSafely()?.navigate(R.id.selectSplitPageFragment)
            }
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
        }
    }

    private fun setupAdapter() {
        binding?.apply {
            rcvFile.adapter = adapter
            adapter.setItemClickListener { filePath ->
                val action = SelectSplitPdfFragmentDirections
                    .actionSelectSplitPdfFragmentToSelectSplitPageFragment(filePath)
                findNavControllerSafely()?.navigate(action)
            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.listFileState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .onEach { fileState ->
                    when (fileState) {
                        is FileInfoState.Error -> {
                            Log.e("---MergeToPdf", "State Error: ${fileState.message}")
                            toast(fileState.message)
                        }
                        is FileInfoState.Success -> {
                            adapter.updateItems(ArrayList(fileState.fileMergeInfo))
                            adapter.notifyDataSetChanged()
                        }
                    }
                }.launchIn(lifecycleScope)
        }
    }
}