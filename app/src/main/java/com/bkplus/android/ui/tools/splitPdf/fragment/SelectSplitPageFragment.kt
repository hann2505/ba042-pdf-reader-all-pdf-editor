package com.bkplus.android.ui.tools.splitPdf.fragment

import android.util.Log
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bkplus.android.SharedViewModel
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitFile
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitPageAdapter
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SelectPageViewModel
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toArrayList
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPageBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File
import java.util.ArrayList

@AndroidEntryPoint
class SelectSplitPageFragment : BaseFragment<FragmentSelectPageBinding, SelectPageViewModel>() {
    override val viewModel: SelectPageViewModel by viewModels()
    override val layoutId = R.layout.fragment_select_page

    private val sharedViewModel: SharedViewModel by activityViewModels()

    private val adapter by lazy {
        SplitPageAdapter()
    }

    private val args: SelectSplitPageFragmentArgs by navArgs()

    private val file get() = File(args.storagePath)

    override fun setupData() {
        super.setupData()
        viewModel.fetchListBitMapFromFile(file, sharedViewModel.listItemPageSelect)
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {

        }
        setupAdapter()
        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnContinue.setOnClickListener {
                sharedViewModel.listSplitFile.add(
                    SplitFile(
                        "Split_${System.currentTimeMillis()}.pdf",
                        sharedViewModel.listItemPageSelect
                    )
                )
                findNavControllerSafely()?.navigate(R.id.splitPdfFragment)
            }
            imgBack.setOnClickListener {
                sharedViewModel.listItemPageSelect.clear()
                findNavControllerSafely()?.popBackStack()
            }
            tvDeselect.setOnSingleClickListener {
                sharedViewModel.listItemPageSelect.clear()
                viewModel.deselectAll()
            }
        }
        setupAdapterListener()
    }

    private fun setupAdapter() {
        binding?.apply {
            rcvImage.adapter = adapter
        }
    }

    private fun setupAdapterListener() {
        adapter.setItemClickListener { selectPageItem ->
            viewModel.toggleSelection(selectPageItem)
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.listBitMap
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .onEach { selectPageItems ->
                    adapter.updateItems(ArrayList(selectPageItems))
                    adapter.notifyDataSetChanged()
                    sharedViewModel.listItemPageSelect = selectPageItems.filter {
                        it.isSelected
                    }.toArrayList()
                    val isSelected = sharedViewModel.listItemPageSelect.isNotEmpty()
                    binding?.isSelectedFile = isSelected
                    binding?.btnContinue?.isSelected = isSelected
                    Log.e("---SelectPageFragment", "listBitMap: ${sharedViewModel.listItemPageSelect}")

                }
                .launchIn(lifecycleScope)
        }
    }
}