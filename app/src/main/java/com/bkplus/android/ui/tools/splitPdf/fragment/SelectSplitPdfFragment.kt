package com.bkplus.android.ui.tools.splitPdf.fragment

import android.util.Log
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.MainActivity
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.splitPdf.adapter.SelectPdfAdapter
import com.bkplus.android.ui.tools.splitPdf.viewmodel.FileInfoState
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SelectPdfViewModel
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.getSamplePdfFile
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.requestStoragePermission
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toFileInfo
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SelectSplitPdfFragment : BaseFragment<FragmentSelectPdfBinding, SelectPdfViewModel>() {
    override val viewModel: SelectPdfViewModel by viewModels()
    override val layoutId = R.layout.fragment_select_pdf

    private val adapter by lazy {
        SelectPdfAdapter()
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
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            layoutNoFiles.btnGoToSet.setOnSingleClickListener {
                activity.requestStoragePermission(
                    childFragmentManager,
                    context,
                    (activity as? MainActivity)?.storagePermissionResultLauncher,
                    {
                        fetchData()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchData()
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
                            Log.e("---SelectSplitFragment", "State Error: ${fileState.message}")
                            toast(fileState.message)
                        }
                        is FileInfoState.Success -> {
                            if (fileState.fileInfo.isEmpty()) {
                                adapter.updateItems(
                                    arrayListOf(
                                        getSamplePdfFile(context).toFileInfo(context)
                                    )
                                )
                                Log.e("---SelectSplitFragment", "State Success: ${getSamplePdfFile(context).toFileInfo(context)}")
                            } else {
                                adapter.updateItems(ArrayList(fileState.fileInfo))
                            }
                            adapter.notifyDataSetChanged()
                            binding?.isEmpty = fileState.fileInfo.isEmpty()
                        }
                    }
                }.launchIn(lifecycleScope)
        }
    }

    private fun fetchData() {
        context?.let {
            if (checkPermission(it)) {
                binding?.layoutNoFiles?.root.gone()
                binding?.rcvFile?.visible()
                viewModel.fetchAllPdfFiles()
            } else {
                binding?.rcvFile?.gone()
                binding?.layoutNoFiles?.root.visible()
            }
        }
    }
}