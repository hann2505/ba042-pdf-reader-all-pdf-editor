package com.bkplus.android.ui.main.recent

import android.view.View
import androidx.core.content.FileProvider
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ads.bkplus_ads.core.callforward.BkPlusAppOpenAdManager
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.data.local.favorite_database.FileInfo
import com.bkplus.android.ui.main.favorite.FavoriteViewModel
import com.bkplus.android.ui.main.home.HomeFragment

import com.bkplus.android.ui.main.home.ReaderViewModel
import com.bkplus.android.ui.widget.bottomdialog.BottomMore
import com.bkplus.android.ultis.Constants
import com.bkplus.android.ultis.checkPermission
import com.bkplus.android.ultis.gone
import com.bkplus.android.ultis.shareFile
import com.bkplus.android.ultis.visible
import com.bkplus.base.R
import com.bkplus.base.databinding.FragmentRecentNavBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.io.File

@AndroidEntryPoint
class RecentNavFragment : BaseFragment<FragmentRecentNavBinding, ReaderViewModel>() {
    override val layoutId: Int
        get() = R.layout.fragment_recent_nav

    override val viewModel: ReaderViewModel by viewModels()
    private val adapter by lazy { RecentAdapter() }
    private val favouriteViewModel: FavoriteViewModel by viewModels()

    override fun setupUI() {
        super.setupUI()
        observeData()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.layoutNoFilePermission?.btnGoToSet?.setOnClickListener {
            BkPlusAppOpenAdManager.disableAdResume()
            (parentFragment as? HomeFragment)?.requestStoragePermission {
                fetchData()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (binding?.rcvItem?.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(0, 0)

        fetchData()
    }

    override fun setupData() {
        super.setupData()
        binding?.apply {
            adapter.setOnClickListener(object : RecentAdapter.EventClickFileItem{
                override fun onClickItem(fileInfo: FileInfo) {
                    if (!fileInfo.isEncrypted) {
                        findNavController().navigate(
                            R.id.readerViewPdfFragment,
                            bundleOf(
                                Constants.PASSWORD to "",
                                Constants.FILE_INFO to fileInfo
                            )
                        )
                    } else {
                        showBottomSheetPassword(fileInfo)
                    }
                }

                override fun onClickMore(view: View, item: FileInfo) {
                    BottomMore.newInstance(item).apply {
                        clickBottomListener = object : BottomMore.ClickBottomListener {
                            override fun onFavoriteChanged(
                                fileInfo: FileInfo,
                                isFavorite: Boolean
                            ) {
                                adapter.updateFavorite(fileInfo, isFavorite)
                            }

                            override fun onClickDelete(path: String) {
                                adapter.deleteItem(path)
                            }

                            override fun onShareFile(path: String) {
                                context?.let { ctx ->
                                    val file = File(path)
                                    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
                                    shareFile(ctx, uri)
                                }
                            }
                            override fun onRename(fileInfo: FileInfo, newName: String) {
                                adapter.updateName(fileInfo, newName)
                            }
                        }
                    }.show(childFragmentManager)
                }

                override fun onClickFavorite(fileInfo: FileInfo, isFavorite: Boolean) {
                    if (isFavorite) {
                        favouriteViewModel.addFavourite(fileInfo.toEntity())
                    } else {
                        favouriteViewModel.removeFavourite(fileInfo.toEntity())
                    }
                }
            })
            rcvItem.adapter = adapter
        }
//        fetchData()
    }

    private fun observeData() {
        viewModel.listFileInfo
            .flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                if (list.isEmpty()) {
                    binding?.layoutNoFiles?.root?.visible()
                    binding?.layoutNoFiles?.tvDescrip?.text = getString(R.string.no_recent_files)
                    binding?.layoutNoFilePermission?.root?.gone()
                    binding?.rcvItem?.gone()
                } else {
                    binding?.layoutNoFiles?.root?.gone()
                    binding?.layoutNoFilePermission?.root?.gone()
                    binding?.rcvItem?.visible()
                    val groupedList = viewModel.groupFilesByDate(requireContext(), list)
                    adapter.submitList(groupedList)
                }
            }
            .launchIn(lifecycleScope)
    }


    private fun fetchData() {
        if (!checkPermission(requireContext())) {
            binding?.layoutNoFilePermission?.root?.visible()
            binding?.layoutNoFiles?.root?.gone()
            return
        }
//        viewModel.fetchPDFFiles().observe(viewLifecycleOwner) { list ->
//            if (list.isNullOrEmpty()) {
//                binding?.layoutNoFiles?.root?.visible()
//                binding?.layoutNoFiles?.tvDescrip?.text = getString(R.string.no_recent_files)
//                binding?.layoutNoFilePermission?.root?.gone()
//                binding?.rcvItem?.gone()
//            } else {
//                binding?.layoutNoFiles?.root?.gone()
//                binding?.layoutNoFilePermission?.root?.gone()
//                binding?.rcvItem?.visible()
//                val groupedList = viewModel.groupFilesByDate(requireContext(), list)
//                adapter.submitList(groupedList)
//            }
//        }
        viewModel.fetchPDFFiles(context, favouriteViewModel.isFavourite(Constants.SAMPLE_PDF_PATH))
    }
}