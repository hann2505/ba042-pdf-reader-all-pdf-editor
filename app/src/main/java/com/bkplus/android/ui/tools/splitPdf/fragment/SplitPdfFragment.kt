package com.bkplus.android.ui.tools.splitPdf.fragment

import android.net.Uri
import android.util.Log
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.admob.bkp.library.adnative.NativeAdType
import com.bkplus.android.SharedViewModel
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.SuccessFragment
import com.bkplus.android.ui.tools.splitPdf.adapter.SplitAdapter
import com.bkplus.android.ui.tools.splitPdf.adapter.SuccessSplitFile
import com.bkplus.android.ui.tools.splitPdf.viewmodel.SplitPdfViewModel
import com.bkplus.android.ui.widget.ProcessDialog
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.saveBitmapsAsPdf
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.showSplitSuccessDialog
import com.bkplus.android.ultis.toastDebug
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentMergePdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.getValue
import kotlin.io.path.Path

import androidx.lifecycle.withResumed
import com.admob.bkp.library.adresume.AdmobAdResumeManager

@AndroidEntryPoint
class SplitPdfFragment : BaseFragment<FragmentMergePdfBinding, SplitPdfViewModel>() {
    override val viewModel: SplitPdfViewModel by viewModels()
    override val layoutId = R.layout.fragment_merge_pdf

    @Inject
    lateinit var basePrefers: BasePrefers

    @Inject
    lateinit var adsContainer: AdsContainer


    private val sharedViewModel: SharedViewModel by activityViewModels()

    private val processDialog: ProcessDialog by lazy { ProcessDialog() }


    private val adapter by lazy {
        SplitAdapter()
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            tvAdd.text = getString(R.string.more_page)
            tvFolderName.text = getString(R.string.split_pdf)
            imgReward.visibility = if (basePrefers.reward_inside) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        setupAdapter()
    }

    override fun onStart() {
        super.onStart()
        showNativeAd()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            tvAdd.setOnSingleClickListener {
//                sharedViewModel.listItemPageSelect.clear()
                findNavControllerSafely()?.popBackStack()
            }
            imgBack.setOnSingleClickListener {
                sharedViewModel.listSplitFile.clear()
                sharedViewModel.listItemPageSelect.clear()
                findNavControllerSafely()?.popBackStack()
            }
            btnMerge.setOnSingleClickListener {
                AdmobAdResumeManager.getInstance().disableForNextResume()
                adsContainer.loadAndShowReward(
                    requireActivity(),
                    basePrefers.reward_inside,
                    AdUnit.REWARD_INSIDE,
                    AdUnit.REWARD_INSIDE,
                ) {
                    splitPdf()
                }

            }
        }
        setupAdapterListener()
    }

    private fun setupAdapter() {
        binding?.apply {
            rcvFile.adapter = adapter
            adapter.updateItems(sharedViewModel.listSplitFile)
            setupSplitButton()
        }
    }

    private fun setupAdapterListener() {
        adapter.setItemRemoveListener {
            sharedViewModel.listSplitFile.remove(it)
            adapter.updateItems(sharedViewModel.listSplitFile)
            adapter.notifyDataSetChanged()
            setupSplitButton()
        }
    }

    private fun setupSplitButton() {
        binding?.apply {
            isEmpty = sharedViewModel.listSplitFile.isEmpty()
            btnMerge.apply {
                isSelected = sharedViewModel.listSplitFile.isNotEmpty()
                isEnabled = sharedViewModel.listSplitFile.isNotEmpty()
            }
            btnMerge.text = getString(R.string.split_file, sharedViewModel.listSplitFile.size)
        }
    }

    private fun splitPdf() {
        val ctx = context ?: return
        lifecycleScope.launch {
            lifecycle.withResumed {
                showProcessing()
                var listUri: ArrayList<SuccessSplitFile> = arrayListOf()
                lifecycleScope.launch(Dispatchers.IO) {
                    for (item in sharedViewModel.listSplitFile) {
                        val listBitmap = item.listSplitPage.map { it.bitmap }
                        Log.d("---SplitPdfFragment", "splitPdf: $listBitmap")
                        val targetUri = saveBitmapsAsPdf(ctx, listBitmap, item.name)
                        targetUri?.let {
                            listUri.add(
                                SuccessSplitFile(
                                    name = item.name,
                                    uri = it,
                                    isSelected = if (sharedViewModel.listSplitFile.indexOf(item) == 0) {
                                        true
                                    } else
                                        false
                                )
                            )
                        }
                        Log.d("---SplitPdfFragment", "splitPdf: $targetUri")
                    }
                    withContext(Dispatchers.Main) {
                        if (!isAdded || isStateSaved) return@withContext
                        if (listUri.isNotEmpty()) {
                            sharedViewModel.clearListUriSelected()
                            showSplitSuccessDialog(
                                childFragmentManager,
                                listUri,
                                object : SuccessFragment.EventClickListener {
                                    override fun onBackClick() {}

                                    override fun onHomeClick() {
                                        sharedViewModel.listSplitFile.clear()
                                        sharedViewModel.listItemPageSelect.clear()
                                    }

                                }
                            )
                            if (processDialog.isAdded || processDialog.isVisible) {
                                try { processDialog.dismiss() } catch (_: Exception) {}
                            }

                        } else {
                            if (processDialog.isAdded || processDialog.isVisible) {
                                toastDebug("Something went wrong")
                                try { processDialog.dismiss() } catch (_: Exception) {}
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showProcessing() {
        if (isAdded && !isStateSaved && !processDialog.isAdded) {
            try {
                processDialog.apply {
                    isCancelable = false
                }.show(childFragmentManager, ProcessDialog::class.java.simpleName)
            } catch (e: Exception) {
                Log.e("---SplitPdfFragment", "showProcessing error: ${e.message}")
            }
        }
    }
    private fun showNativeAd(){
        binding?.apply {
            adsContainer.loadAndShowNative(
                this@SplitPdfFragment,
                basePrefers.native_split_pdf && basePrefers.native_inside,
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