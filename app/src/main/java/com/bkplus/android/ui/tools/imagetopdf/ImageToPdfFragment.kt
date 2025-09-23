package com.bkplus.android.ui.tools.imagetopdf

import android.net.Uri
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bkplus.android.SharedViewModel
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
    override val layoutId: Int
        get() = R.layout.fragment_image_to_pdf

    private val shareViewModel: SharedViewModel by activityViewModels()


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
        }
        folderAdapterListener()
        imageAdapterListener()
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
                    enableDeselectAll(listImageSelected.isNotEmpty())
                    enableContinueButton(listImageSelected.isNotEmpty())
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
                    shareViewModel.clearListUriSelected()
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
        shareViewModel.listUriSelectedLiveData.observe(viewLifecycleOwner) {
            binding?.apply {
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

    private fun enableContinueButton(canContinue: Boolean) {
        binding?.btnContinue?.apply {
            isEnabled = canContinue
            isSelected = canContinue
        }

    }
}