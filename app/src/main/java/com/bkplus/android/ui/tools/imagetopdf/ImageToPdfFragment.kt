package com.bkplus.android.ui.tools.imagetopdf

import android.net.Uri
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ui.tools.imagetopdf.adapter.FolderAdapter
import com.bkplus.android.ui.tools.imagetopdf.adapter.ImageAdapter
import com.bkplus.android.ui.tools.reader.Folder
import com.bkplus.android.ultis.findNavControllerSafely
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.setOnSingleClickListener
import com.bkplus.android.ultis.toArrayList
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentImageToPdfBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ImageToPdfFragment : BaseFragment<FragmentImageToPdfBinding, ImageToPdfViewModel>() {

    private val folderAdapter by lazy { FolderAdapter() }
    private val imageAdapter by lazy { ImageAdapter() }
    override val viewModel: ImageToPdfViewModel by viewModels()
//    private val shareViewModel: ImageShareViewModel by activityViewModels()
    override val layoutId: Int
        get() = R.layout.fragment_image_to_pdf


    override fun onStart() {
        super.onStart()
    }

    override fun setupData() {
        super.setupData()
        viewModel.fetchAllFolder()
        setupListImageAdapter(viewModel.getAlbumHaveAllFile())
    }

    override fun setupUI() {
        super.setupUI()
        binding?.apply {
            isSelectedFolder = false
            btnContinue.isSelected = false
            rcvImage.adapter = imageAdapter
            rcvFolder.adapter = folderAdapter
            tvFolderName.text = viewModel.getAlbumHaveAllFile()?.name
            tvSelectedItem.text = getString(R.string.image_selected, 0)
            enableDeselectAll(false)
        }
        observerData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            imgBack.setOnSingleClickListener {
                findNavControllerSafely()?.popBackStack()
            }
            tvFolderName.setOnSingleClickListener {
                isSelectedFolder = !isSelectedFolder!!
            }

            btnContinue.setOnSingleClickListener {
//                imageAdapter.listItemSelected.clear()
            }
            tvDeselect.setOnSingleClickListener {
                imageAdapter.clearAllSelectedItem()
            }
        }
        folderAdapterListener()
        imageAdapterListener()
    }

//    private fun selectAllImage() {
//        binding?.isSelectedAll = !(binding?.isSelectedAll ?: false)
//
//        val allPhotos = viewModel.getAlbumHaveAllFile()?.photos.orEmpty()
//        val isNotAllSelected = imageAdapter.listItemSelected.size != allPhotos.size
//
//        if (isNotAllSelected) {
//            val selectedPhotos = allPhotos.toMutableList()
//            imageAdapter.listItemSelected = selectedPhotos as ArrayList<Uri>
//            imageAdapter.notifyAllItem(selectedPhotos)
////            shareViewModel.listFileSelected = imageAdapter.listItemSelected.take(50).toArrayList()
//            binding?.isSelectedFile = true
//        } else {
//            imageAdapter.listItemSelected.clear()
//            shareViewModel.listFileSelected.clear()
//            imageAdapter.notifyAllItem(ArrayList(viewModel.currentAlbumLiveData.value?.photos.orEmpty()))
//            smallAdapter.clear()
//            binding?.isSelectedFile = false
//        }
//    }

    private fun imageAdapterListener() {
        imageAdapter.clickImageListener = object : ImageAdapter.ClickImageListener {
            override fun onClickImage(listImageSelected: ArrayList<Uri>) {
                binding?.apply {
                    btnContinue.isSelected = listImageSelected.isNotEmpty()
                    if (listImageSelected.size == 1) {
                        tvSelectedItem.text = getString(R.string.image_selected, listImageSelected.size)
                    } else if (listImageSelected.size > 1) {
                        tvSelectedItem.text = getString(R.string.images_selected, listImageSelected.size)
                    }
                    enableDeselectAll(listImageSelected.isNotEmpty())
//                    shareViewModel.listFileSelected =
                    imageAdapter.listItemSelected.take(50).toArrayList()
//                    rcvImageSmall.smoothScrollToPosition(lastIndex)
                }
            }

            override fun onClickPreview(uri: Uri, selected: Boolean, index: Int) {
//                val position = viewModel.getAlbumHaveAllFile()?.photos?.indexOf(uri) ?: 0
//                val total = viewModel.getAlbumHaveAllFile()?.photos?.size ?: 0
//                val uriImage = uri.toString()
//                val popupPreview = PreviewImageDialogFragment.newInstance(
//                    isCheckSelected = selected,
//                    position = position,
//                    total = total,
//                    index = index,
//                    uri = uriImage,
//                    sizeListSelected = imageAdapter.listItemSelected.size
//                )
//                popupPreview.setListImageSelected(imageAdapter.listItemSelected)
//                popupPreview.checkSelectedListener = { listImageSelected ->
//                    imageAdapter.listItemSelected = listImageSelected
//                    imageAdapter.notifyDataSetChanged()
//                    smallAdapter.notifyAllItem(listImageSelected)
//                    binding?.apply {
//                        isSelectedFile = listImageSelected.isNotEmpty()
//                        isSelectedAll = listImageSelected.containsAll(imageAdapter.items)
//                    }
//                }
////                popupPreview.importImageInListSelected = { listSelected ->
////                    shareViewModel.listFileSelected = listSelected.take(50).toArrayList()
////                    findNavControllerSafely()?.navigate(R.id.editImageFragment)
////                    imageAdapter.listItemSelected.clear()
////                }
//                popupPreview.show(childFragmentManager)
            }
        }
    }

    private fun folderAdapterListener() {
        folderAdapter.clickFolderNameListener = object : FolderAdapter.ClickFolderNameListener {
            override fun onClickFolderName(item: Folder) {
                viewModel.setCurrentAlbum(item)
                binding?.apply {
                    tvFolderName.text = item.name
                    isSelectedFolder = false
                }
            }
        }
    }

    private fun observerData() {
        lifecycleScope.launch {
            viewModel.listAlbum.collect {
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
            binding?.apply {
                tvFolderName.text = it.name
            }
            setupListImageAdapter(it)
        }
    }

    private fun setupListImageAdapter(it: Folder?) {
        binding?.apply {
            if (it?.photos?.isNotEmpty() == true) {
                rcvImage.visible()
                imageAdapter.updateItems((it.photos ?: ArrayList()))
                emptyFolder.gone()
            } else {
                emptyFolder.visible()
                rcvImage.gone()
            }
        }
    }

    private fun setupListAlbumAdapter(news: List<Folder>) {
        folderAdapter.updateItems(ArrayList(news))
    }

    private fun enableDeselectAll(canBeDeselectedAll: Boolean) {
        binding?.tvDeselect?.apply {
            isEnabled = canBeDeselectedAll
            alpha = if (canBeDeselectedAll) {
                1f
            } else {
                0.5f
            }
        }

    }
}