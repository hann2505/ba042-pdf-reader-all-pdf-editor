package com.bkplus.android.ui.splash.onboard

import androidx.databinding.ViewDataBinding
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.adapter.BaseViewPagerAdapter
import com.bkplus.android.ultis.orZero
import com.bkplus.android.ultis.safeNavigate
import com.bkplus.android.ultis.setOnSingleClickListener
import com.harrison.myapplication.R
import com.harrison.myapplication.databinding.FragmentOnboardBinding

class OnboardFragment : BaseFragmentNotRequireVM<FragmentOnboardBinding>() {
    override val layoutId: Int
        get() = R.layout.fragment_onboard

    private var previousPosition = 0
    private var scrollingViewPager: Boolean = false

    override fun setupUI() {
        super.setupUI()
        val fragmentList: ArrayList<BaseFragmentNotRequireVM<out ViewDataBinding>> = arrayListOf(
            OnboardChildFragment.newInstance(
                0,
                R.drawable.ob1,
                R.string.ob1_title,
                R.string.ob1_description
            ),
            OnboardChildFragment.newInstance(
                1,
                R.drawable.ob2,
                R.string.ob2_title,
                R.string.ob2_description
            ),
            OnboardChildFragment.newInstance(
                2,
                R.drawable.ob3,
                R.string.ob3_title,
                R.string.ob3_description
            ),
            OnboardChildFragment.newInstance(
                3,
                R.drawable.ob4,
                R.string.ob4_title,
                R.string.ob4_description
            ),
        )
        val adapter = BaseViewPagerAdapter(childFragmentManager, lifecycle)
        adapter.init(fragmentList)
        binding?.viewpagerOnboard?.adapter = adapter
        binding?.viewpagerOnboard?.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> {
//                        TrackingManager.tracking(EventTracking.fb005_onboarding_1)
//                        AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_1)
                    }

                    1 -> {
//                        TrackingManager.tracking(EventTracking.fb005_onboarding_2)
//                        AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_2)
                    }

                    2 -> {
//                        TrackingManager.tracking(EventTracking.fb005_onboarding_3)
//                        AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_3)
                    }

                    3 -> {
//                        TrackingManager.tracking(EventTracking.fb005_onboarding_4)
//                        AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_4)
                    }
                }
                if (position == 3) {
                    binding?.continueButton?.setText(R.string.get_started_btn)
                } else {
                    binding?.continueButton?.setText(R.string.next)
                }
            }

            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)
                when (state) {
                    ViewPager2.SCROLL_STATE_DRAGGING -> {
                        scrollingViewPager = true
                    }

                    ViewPager2.SCROLL_STATE_IDLE -> {
                        if (scrollingViewPager) {
                            if (previousPosition < binding?.viewpagerOnboard?.currentItem.orZero()) {
//                                TrackingManager.tracking(EventTracking.fb005_onboarding_swipe_right)
//                                AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_swipe_right)
                            } else if (previousPosition > binding?.viewpagerOnboard?.currentItem.orZero()) {
//                                TrackingManager.tracking(EventTracking.fb005_onboarding_swipe_left)
//                                AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_swipe_left)
                            }
                        }
                        previousPosition = binding?.viewpagerOnboard?.currentItem.orZero()
                        scrollingViewPager = false
                    }
                }
            }
        })
        binding?.apply { indicatorView.attachTo(viewpagerOnboard) }
    }

    override fun onStart() {
        super.onStart()
        if (BasePrefers.getPrefsInstance().restart_onboarding) {
            binding?.apply {
                viewpagerOnboard.setCurrentItem(0, false)
                indicatorView.attachTo(viewpagerOnboard) // because after change current item of view pager, the indicator is not updated
            }
        }
    }

    override fun setupListener() {
        super.setupListener()

        binding?.apply {
            continueButton.setOnSingleClickListener {
                when (viewpagerOnboard.currentItem) {
                    0 -> {
//                    AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_1_next)
//                    TrackingManager.tracking(EventTracking.fb005_onboarding_1_next)
                    }

                    1 -> {
//                    AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_2_next)
//                    TrackingManager.tracking(EventTracking.fb005_onboarding_2_next)
                    }

                    2 -> {
//                    AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_3_next)
//                    TrackingManager.tracking(EventTracking.fb005_onboarding_3_next)
                    }

                    3 -> {
//                    AdjustTracking.trackingRevenue(EventTokens.fb005_onboarding_4_get_start)
//                    TrackingManager.tracking(EventTracking.fb005_onboarding_4_get_start)
                    }
                }
                if (viewpagerOnboard.currentItem < 3) {
                    viewpagerOnboard.currentItem += 1
                } else {
                    gotoWelcome()
                }
            }
        }
    }

    private fun gotoWelcome() {
        BasePrefers.getPrefsInstance().doneOnboard = true
        safeNavigate(OnboardFragmentDirections.actionOnboardFragmentToWelcomeFragment())
    }
}
