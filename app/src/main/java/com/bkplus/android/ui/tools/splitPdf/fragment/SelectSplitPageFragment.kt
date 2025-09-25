package com.bkplus.android.ui.tools.splitPdf.fragment

import android.util.Log
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitAdapter
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitPageAdapter
import com.bkplus.android.ui.tools.splitPdf.viewmodel.FileInfoState
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SelectPageViewModel
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SplitPdfViewModel
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentSelectPageBinding
import com.bkplus.base.databinding.FragmentSelectPdfBinding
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

    private val adapter by lazy {
        SplitPageAdapter()
    }

    private val args: SelectSplitPageFragmentArgs by navArgs()

    private val file get() = File(args.storagePath)

    override fun setupData() {
        super.setupData()
        viewModel.fetchListBitMapFromFile(file)
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            tvDeselect.gone()
        }
        setupAdapter()
        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            btnContinue.setOnClickListener {

            }
            imgBack.setOnClickListener {
                findNavControllerSafely()?.popBackStack()
            }
        }
    }

    private fun setupAdapter() {
        binding?.apply {
            rcvImage.adapter = adapter
        }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.listBitMap
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .onEach { listBitMap ->
                    Log.e("---SelectPageFragment", "listBitMap: $listBitMap")
                    adapter.updateItems(ArrayList(listBitMap))
                    adapter.notifyDataSetChanged()
                }
                .launchIn(lifecycleScope)
        }
    }
}