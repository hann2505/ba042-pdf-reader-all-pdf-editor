package com.bkplus.android.ui.tools.mergeToPdf

import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.SharedViewModel
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.mergeToPdf.adapter.MergeToPdfAdapter
import com.bkplus.android.ui.tools.mergeToPdf.viewmodel.LatestNewsFileState
import com.bkplus.android.ui.tools.mergeToPdf.viewmodel.SelectFileViewModel
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toArrayList
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.ArrayList

@AndroidEntryPoint
class SelectPdfFragment : BaseFragment<FragmentSelectPdfBinding, SelectFileViewModel>() {
    override val viewModel: SelectFileViewModel by viewModels()
    private val sharedViewModel: SharedViewModel by activityViewModels()

    override val layoutId = R.layout.fragment_select_pdf

    private val adapter by lazy {
        MergeToPdfAdapter()
    }

    override fun setupData() {
        super.setupData()
        viewModel.fetchAllPdfFiles()
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            rcvFile.adapter = adapter
        }
        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        setupAdapterListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                sharedViewModel.clearListFileSelected()
                findNavControllerSafely()?.popBackStack()
            }
            tvDeselect.setOnSingleClickListener {
                viewModel.deselectAllFiles()
            }
            btnContinue.setOnSingleClickListener {

            }
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.listFileState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .onEach { latestNewsFileState ->
                    when (latestNewsFileState) {
                        is LatestNewsFileState.Success -> {
                            adapter.updateItems(ArrayList(latestNewsFileState.fileMergeInfo))
                            adapter.notifyDataSetChanged()
                            binding?.apply {
                                isEmpty = latestNewsFileState.fileMergeInfo.isEmpty()
                                tvSelectedItem.text = getString(
                                    R.string.image_selected,
                                    latestNewsFileState.fileMergeInfo.count { it.isSelected })
                            }
                            setupContinueButton(latestNewsFileState.fileMergeInfo.any { it.isSelected })
                            sharedViewModel.setListFileSelected(
                                latestNewsFileState.fileMergeInfo.filter { it.isSelected }
                                    .map { it.fileInfo }
                                    .toArrayList()
                            )
                        }

                        is LatestNewsFileState.Error -> {
                            Log.e("---MergeToPdf", "State Error: ${latestNewsFileState.message}")
                            toast(latestNewsFileState.message)
                        }
                    }
                }.launchIn(lifecycleScope)
        }
    }

    private fun setupAdapterListener() {
        adapter.setOnItemClickListener { item ->
            viewModel.toggleFileSelection(item.fileInfo, item.isSelected)
        }
    }

    private fun setupContinueButton(canBeClicked: Boolean) {
        binding?.apply {
            btnContinue.isSelected = canBeClicked
            isSelectedFile = canBeClicked
        }
    }
}