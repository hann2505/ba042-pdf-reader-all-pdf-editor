package com.bkplus.android.ui.splash.welcome

import androidx.core.content.ContextCompat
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
        context?.let {
            binding?.continueButton?.apply {
                backgroundTintList =
                    ContextCompat.getColorStateList(it, R.color.naviColor1)
                setTextColor(ContextCompat.getColorStateList(it, R.color.naviColor4))
                isEnabled = false
            }
        }
        adapter = WelcomeAdapter().apply {
            setOnItemClickListener {
                context?.let {
                    if (this.hasSelectedItem()) {
                        binding?.continueButton?.apply {
                            backgroundTintList = ContextCompat.getColorStateList(it, R.color.primary100)
                            elevation = 5f
                            setTextColor(ContextCompat.getColorStateList(it, R.color.white))
                            isEnabled = true
                        }
                    } else {
                        binding?.continueButton?.apply {
                            backgroundTintList =
                                ContextCompat.getColorStateList(it, R.color.naviColor1)
                            setTextColor(ContextCompat.getColorStateList(it, R.color.naviColor4))
                            isEnabled = false
                        }
                    }
                }
            }
        }
        viewModel.categoriesLiveData.observe(viewLifecycleOwner) {
            adapter.updateData(it)
        }
        binding?.rv?.adapter = adapter
        viewModel.fetchCategories()
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            continueButton.setOnSingleClickListener {
                tracking(EventTracking.welcome_next)
                if (adapter.hasSelectedItem()) {
                    goToHome()
                }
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
