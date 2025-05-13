package com.bkplus.android.ui.splash.welcome

import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.fragment.BaseFragment
import com.bkplus.android.ultis.setOnSingleClickListener
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentWelcomeBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.random.Random

@AndroidEntryPoint
class WelcomeFragment : BaseFragment<FragmentWelcomeBinding, WelcomeViewModel>() {
    @Inject
    lateinit var basePrefers: BasePrefers

    override val layoutId: Int
        get() = R.layout.fragment_welcome

    override val viewModel: WelcomeViewModel by viewModels()
    private lateinit var adapter: WelcomeAdapter

    override fun setupUI() {
        super.setupUI()
        tracking(EventTracking.welcome)
        binding?.enableContinue = false
        adapter = WelcomeAdapter().apply {
            onItemClick = { item, pos ->
                viewModel.selectCategory(pos)
            }
        }

        viewModel.categoriesLiveData.observe(viewLifecycleOwner) { listCategory ->
            adapter.submitList(listCategory)
            val enableBtnContinue = listCategory.any { it.isSelected }
            binding?.enableContinue = enableBtnContinue
        }

        binding?.title?.setOnSingleClickListener {
            val random = Random.nextInt(0, 7)
            viewModel.removeAt(random)
            toast(random.toString())
        }
        binding?.rv?.adapter = adapter
        viewModel.fetchCategories()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            continueButton.setOnSingleClickListener {
                tracking(EventTracking.welcome_next)
                goToHome()
            }
        }
    }

    private fun goToHome() {
        basePrefers.doneWelcome = true
        findNavController().navigate(R.id.homeFragment)
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
