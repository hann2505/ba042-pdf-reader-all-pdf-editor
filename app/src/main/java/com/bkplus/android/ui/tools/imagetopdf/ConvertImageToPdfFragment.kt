package com.bkplus.android.ui.tools.imagetopdf

import android.net.Uri
import android.util.Log
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import com.bkplus.android.SharedViewModel
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.imagetopdf.adapter.ConvertAdapter
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.helper.ItemTouchHelperCallback
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentConvertBinding
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.internal.notifyAll

@AndroidEntryPoint
class ConvertImageToPdfFragment : BaseFragment<FragmentConvertBinding, ConvertViewModel>(){
    override val viewModel: ConvertViewModel by viewModels()
    override val layoutId = R.layout.fragment_convert

    private val sharedViewModel: SharedViewModel by activityViewModels()

    private val adapter by lazy { ConvertAdapter() }
//    private val popupProcessing by lazy { PopupProcessing() }

    override fun setupData() {
        super.setupData()
        observeData()
    }

    override fun setupUI() {
        super.setupUI()
        setupAdapter()
//        setupButtonConvert()
    }

    private fun setupAdapter() {
        binding?.rcvImage?.adapter = adapter
        val callback = ItemTouchHelperCallback(adapter)
        val itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(binding?.rcvImage)
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            imgClose.setOnSingleClickListener {
                layoutLongPress.gone()
            }
            btnCovert.setOnSingleClickListener {

            }
        }
        adapterClickListener()
    }

//    private fun convertImageToPdf(newFileName: String) {
//        context?.let { ctx ->
//            lifecycleScope.launch {
//                withContext(Dispatchers.Main) {
//                    showProcessing()
//                }
//                val listPaths = convertBitmapsToCacheFiles(ctx, shareViewModel.listBitMap)
//                val result = createPdfFromImages(ctx, listPaths, newFileName)
//                if (result != null) {
//                    withContext(Dispatchers.Main) {
//                        dismissProcessing(action = {
//                            navigateSuccessFragment(result)
//                        })
//                    }
//                    toastDebug("convert success")
//                    deleteCacheFiles(listPaths)
//                } else {
//                    withContext(Dispatchers.Main) {
//                        dismissProcessing()
//                    }
//                    deleteCacheFiles(listPaths)
//                    toastDebug("convert fail")
//                }
//            }
//        }
//    }
//
//    private fun navigateSuccessFragment(result: Uri) {
//        findNavControllerSafely()?.navigate(
//            ConvertFragmentDirections.actionConvertFragmentToConvertSuccessFragment(
//                result.toString(),
//                Constants.convert
//            )
//        )
//    }
//
//    private fun showProcessing() {
//        popupProcessing.show(childFragmentManager)
//        popupProcessing.isCancelable = false
//    }
//
//    private fun dismissProcessing(action: () -> Unit = {}) {
//        try {
//            if (popupProcessing.isAdded || popupProcessing.isVisible) {
//                popupProcessing.dismiss()
//                action.invoke()
//            }
//        } catch (ex: Exception) {
//            ex.printStackTrace()
//        }
//    }

    private fun observeData() {
        sharedViewModel.listUriSelectedLiveData.observe(viewLifecycleOwner) {
            val fullItems = it + Uri.EMPTY
            adapter.updateItems(fullItems)
            setupButtonConvert(it)
            it.forEachIndexed { index, uri ->
                Log.e("---ConvertImageToPdfFragment", "observeData: $index - $uri")
            }
            adapter.notifyDataSetChanged()
        }
    }

    private fun adapterClickListener() {
        adapter.clickItemConvertListener = object : ConvertAdapter.ClickItemConvertListener {
            override fun closeItem(item: Uri) {
                sharedViewModel.removeUri(item)
            }

            override fun addNewItem() {
                findNavControllerSafely()?.popBackStack()
            }

            override fun moveItem(fromPosition: Int, toPosition: Int) {
                sharedViewModel.reorderItems(fromPosition, toPosition)
            }
        }
    }


    private fun setupButtonConvert(uriList: ArrayList<Uri>) {
        binding?.apply {
            btnCovert.isVisible = uriList.isNotEmpty()
            val count = uriList.size
            btnCovert.text = getString(R.string.convert_page, count)
        }
    }

}