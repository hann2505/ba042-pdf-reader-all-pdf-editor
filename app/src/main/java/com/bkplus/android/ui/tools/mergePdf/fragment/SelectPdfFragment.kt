package com.bkplus.android.ui.tools.mergePdf.fragment

import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.admob.bkp.library.adnative.NativeAdType
import com.admob.bkp.library.adresume.AdmobAdResumeManager
import com.bkplus.android.MainActivity
import com.bkplus.android.SharedViewModel
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.mergePdf.adapter.MergeToPdfAdapter
import com.bkplus.android.ui.tools.mergePdf.viewmodel.LatestNewsFileState
import com.bkplus.android.ui.tools.mergePdf.viewmodel.SelectFileViewModel
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.requestStoragePermission
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toArrayList
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentSelectPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.ArrayList
import javax.inject.Inject

@AndroidEntryPoint
class SelectPdfFragment : BaseFragment<FragmentSelectPdfBinding, SelectFileViewModel>() {
    override val viewModel: SelectFileViewModel by viewModels()
    private val sharedViewModel: SharedViewModel by activityViewModels()

    override val layoutId = R.layout.fragment_select_pdf
    @Inject
    lateinit var adsContainer: AdsContainer
    @Inject
    lateinit var basePrefers: BasePrefers
    private val adapter by lazy {
        MergeToPdfAdapter()
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            rcvFile.adapter = adapter
            tvGuide.text = getString(R.string.select_at_least_2_files)
        }

        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        setupAdapterListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                sharedViewModel.listFileSelected.clear()
                findNavControllerSafely()?.popBackStack()
            }
            tvDeselect.setOnSingleClickListener {
                viewModel.deselectAllFiles()
                sharedViewModel.listFileSelected.clear()
            }
            btnContinue.setOnSingleClickListener {
                findNavControllerSafely()?.navigate(R.id.mergeFragment)
            }
            layoutNoFiles.btnGoToSet.setOnSingleClickListener {
                AdmobAdResumeManager.getInstance().disableForNextResume()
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

    override fun onStart() {
        super.onStart()
        showNativeAd()
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.listFileState
                .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .onEach { latestNewsFileState ->
                    when (latestNewsFileState) {
                        is LatestNewsFileState.Success -> {
                            val fileInfo = latestNewsFileState.fileMergeInfo
                            adapter.updateItems(ArrayList(fileInfo))
                            adapter.notifyDataSetChanged()
                            binding?.apply {
                                isEmpty = fileInfo.isEmpty()
                                canBeDeselected = fileInfo.any { it.isSelected }
                                tvSelectedItem.text = getString(
                                    R.string.file_selected,
                                    fileInfo.count { it.isSelected })
                            }
                            setupContinueButton(fileInfo.filter { it.isSelected }.size > 1)
                            sharedViewModel.listFileSelected =
                                fileInfo.filter { it.isSelected }
                                    .map { it.fileInfo }
                                    .toArrayList()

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
            viewModel.toggleFileSelection(context, item.fileInfo, item.isSelected)
        }
    }

    private fun setupContinueButton(canBeClicked: Boolean) {
        binding?.apply {
            btnContinue.isSelected = canBeClicked
            isSelectedFile = canBeClicked
        }
    }

    private fun fetchData() {
        context?.let {
            if (checkPermission(it)) {
                binding?.apply {
                    layoutNoFiles.root.gone()
                    tvDeselect.visible()
                    layoutListItemBottom.visible()
                    rcvFile.visible()
                }
                viewModel.fetchAllPdfFiles(context, sharedViewModel.listFileSelected)
            } else {
                binding?.apply {
                    layoutNoFiles.root.visible()
                    tvDeselect.gone()
                    layoutListItemBottom.gone()
                    rcvFile.gone()
                }
            }
        }
    }
    private fun showNativeAd(){
        binding?.apply {
            adsContainer.loadAndShowNative(
                this@SelectPdfFragment,
                basePrefers.native_merge_pdf && basePrefers.native_inside,
                AdUnit.NATIVE_INSIDE,
                AdUnit.NATIVE_INSIDE_2F,
                frNativeAdsActivity,
                shimmerContainerNative1,
                flAdplaceholderActivity,
                R.layout.native_medium,
                NativeAdType.MEDIUM_2
            )
        }
    }
}