package com.bkplus.android.ui.tools.imageToPdf.fragment

import android.net.Uri
import android.util.Log
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.admob.bkp.library.adnative.NativeAdType
import com.admob.bkp.library.adresume.AdmobAdResumeManager
import com.bkplus.android.MainActivity
import com.bkplus.android.SharedViewModel
import com.bkplus.android.ads.AdUnit
import com.bkplus.android.ads.AdsContainer
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.imageToPdf.adapter.FolderAdapter
import com.bkplus.android.ui.tools.imageToPdf.adapter.ImageAdapter
import com.bkplus.android.ui.tools.imageToPdf.viewmodel.ImageToPdfViewModel
import com.bkplus.android.ui.tools.imageToPdf.viewmodel.LatestNewsFolderState
import com.bkplus.android.ui.tools.reader.Folder
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.requestStoragePermission
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toArrayList
import com.bkplus.android.ultis.visible
import com.pdf.reader.all.editor.BuildConfig
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentImageToPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ImageToPdfFragment : BaseFragment<FragmentImageToPdfBinding, ImageToPdfViewModel>() {
    @Inject
    lateinit var adsContainer: AdsContainer
    @Inject
    lateinit var basePrefers: BasePrefers

    private val folderAdapter by lazy { FolderAdapter() }
    private val imageAdapter by lazy { ImageAdapter() }
    override val viewModel: ImageToPdfViewModel by viewModels()
    override val layoutId: Int
        get() = R.layout.fragment_image_to_pdf

    private val shareViewModel: SharedViewModel by activityViewModels()

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            isSelectedFolder = false
            rcvImage.adapter = imageAdapter
            rcvFolder.adapter = folderAdapter
            tvFolderName.text = viewModel.getAlbumHaveAllFile()?.name
            tvSelectedItem.text = getString(R.string.image_selected, 0)
        }
        observerData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                shareViewModel.clearListUriSelected()
                findNavControllerSafely()?.popBackStack()
            }
            tvFolderName.setOnSingleClickListener {
                isSelectedFolder = !isSelectedFolder!!
            }

            btnContinue.setOnSingleClickListener {
                findNavControllerSafely()?.navigate(R.id.convertImageToPdfFragment)
            }
            tvDeselect.setOnSingleClickListener {
                imageAdapter.clearAllSelectedItem()
                shareViewModel.clearListUriSelected()
                tvSelectedItem.text = getString(R.string.image_selected, 0)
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
        folderAdapterListener()
        imageAdapterListener()
    }
    override fun onStart() {
        super.onStart()
        showNativeAd()
    }

    override fun onResume() {
        super.onResume()
        fetchData()
    }

    private fun imageAdapterListener() {
        imageAdapter.clickImageListener = object : ImageAdapter.ClickImageListener {
            override fun onClickImage(listImageSelected: ArrayList<Uri>) {
                binding?.apply {
                    btnContinue.isSelected = listImageSelected.isNotEmpty()
                    if (listImageSelected.size <= 1) {
                        tvSelectedItem.text = getString(R.string.image_selected, listImageSelected.size)
                    } else if (listImageSelected.size > 1) {
                        tvSelectedItem.text = getString(R.string.images_selected, listImageSelected.size)
                    }
                    imageAdapter.listItemSelected.take(50).toArrayList()
                    shareViewModel.setListUriSelected(listImageSelected)
                }
            }

            override fun onClickPreview(uri: Uri, selected: Boolean, index: Int) {}
        }
    }

    private fun folderAdapterListener() {
        folderAdapter.clickFolderNameListener = object : FolderAdapter.ClickFolderNameListener {
            override fun onClickFolderName(item: Folder) {
                viewModel.setCurrentAlbum(item)
                binding?.apply {
                    tvFolderName.text = item.name
                    isSelectedFolder = false
                    imageAdapter.clearAllSelectedItem()
                    shareViewModel.clearListUriSelected()
                }
            }
        }
    }

    private fun observerData() {
        lifecycleScope.launch {
            viewModel.listFolder.collect {
                when (it) {
                    is LatestNewsFolderState.Success -> {
                        setupListAlbumAdapter(it.news)
                    }

                    is LatestNewsFolderState.Error -> {

                    }
                }
            }
        }
        viewModel.currentFolder.observe(viewLifecycleOwner) {
            Log.d("---ImageToPdfFragment", "${it.name}")
            binding?.apply {
                tvFolderName.text = it.name
            }
            setupListImageAdapter(it)
        }
        shareViewModel.listUriSelectedLiveData.observe(viewLifecycleOwner) {
            binding?.apply {
                this.isSelectedFile = it.isEmpty()
                if (it.size <= 1)
                    tvSelectedItem.text = getString(R.string.image_selected, it.size)
                else
                    tvSelectedItem.text = getString(R.string.images_selected, it.size)
                enableDeselectAll(it.isNotEmpty())
                enableContinueButton(it.isNotEmpty())
                imageAdapter.listItemSelected = it
            }
        }
    }

    private fun setupListImageAdapter(it: Folder?) {
        binding?.apply {
            if (it?.photos?.isNotEmpty() == true) {
                imageAdapter.updateItems((it.photos ?: ArrayList()))
                isEmpty = false
            } else {
                isEmpty = true
            }
        }
    }

    private fun setupListAlbumAdapter(news: List<Folder>) {
        folderAdapter.updateItems(ArrayList(news))
    }

    private fun enableDeselectAll(canBeDeselectedAll: Boolean) {
        binding?.apply {
            isSelectedFile = canBeDeselectedAll
        }

    }

    private fun enableContinueButton(canContinue: Boolean) {
        binding?.btnContinue?.apply {
            isSelected = canContinue
        }
    }

    private fun fetchData() {
        context?.let {
            if (checkPermission(it)) {
                binding?.apply {
                    layoutNoFiles.root.gone()
                    tvDeselect.visible()
                    layoutListItemBottom.visible()
                    tvFolderName.visible()
                    rcvImage.visible()
                }
                viewModel.fetchAllFolder(context)
            } else {
                binding?.apply {
                    layoutNoFiles.root.visible()
                    tvDeselect.gone()
                    layoutListItemBottom.gone()
                    tvFolderName.gone()
                }
            }
        }
    }
    private fun showNativeAd(){
        binding?.apply {
            adsContainer.loadAndShowNative(
                this@ImageToPdfFragment,
                basePrefers.native_image_to_pdf && basePrefers.native_inside,
                AdUnit.NATIVE_INSIDE,
                AdUnit.NATIVE_INSIDE_2F,
                frNativeAdsActivity,
                shimmerContainerNative1,
                flAdplaceholderActivity,
                R.layout.native_medium,
                NativeAdType.MEDIUM_1
            )
        }
    }
}