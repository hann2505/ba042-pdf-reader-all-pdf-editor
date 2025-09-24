package com.bkplus.android.ui.tools.mergeToPdf

import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.SharedViewModel
import com.bkplus.android.common.dialog.BaseFullScreenDialogFragment
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.tools.mergeToPdf.adapter.MergePdfAdapter
import com.bkplus.android.ui.tools.mergeToPdf.viewmodel.MergePdfViewModel
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentMergePdfBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MergePdfFragment : BaseFragment<FragmentMergePdfBinding, MergePdfViewModel>() {

    override val viewModel: MergePdfViewModel by viewModels()

    private val sharedViewModel: SharedViewModel by activityViewModels()
    override val layoutId = R.layout.fragment_merge_pdf

    private val adapter by lazy { MergePdfAdapter() }

    override fun setupUI() {
        super.setupUI()
//        observeData()
        adapter.updateItems(sharedViewModel.listFileSelected)
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            tvAdd.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
        }
        setupAdapterListener()
    }

//    private fun observeData() {
//        lifecycleScope.launch {
//            sharedViewModel.listFileInfo
//                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
//                .onEach { listFileInfo ->
//                    adapter.updateItems(listFileInfo)
//                    binding?.apply {
//                        btnMerge.text = getString(R.string.merge_file, listFileInfo.size)
//                        isEmpty = listFileInfo.isEmpty()
//                    }
//                    Log.d("----MergePdfFragment", "observeData: ${listFileInfo.size}")
//                }.launchIn(lifecycleScope)
//        }
//    }

    private fun setupAdapterListener() {
        binding?.rcvFile?.adapter = adapter
        adapter.setItemClickLister(object : MergePdfAdapter.ItemClickListener {
            override fun onRemove(item: FileInfo) {
                sharedViewModel.listFileSelected.remove(item)
                adapter.updateItems(sharedViewModel.listFileSelected)
                adapter.notifyDataSetChanged()
            }

            override fun onMove(fromPosition: Int, toPosition: Int) {

            }

        })
    }

    private fun setupMergeButton(canBeClicked: Boolean) {
        binding.apply {

        }
    }

}