package com.bkplus.android.ui.splash.onboard

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.viewpager2.widget.ViewPager2
import com.bkplus.android.ads.EventTracking
import com.bkplus.android.ads.tracking
import com.bkplus.android.common.BasePrefers
import com.bkplus.android.common.adapter.BaseViewPagerAdapter
import com.bkplus.android.common.fragment.BaseFragmentNotRequireVM
import com.bkplus.android.ultis.orZero
import com.bkplus.android.ultis.safeNavigate
import com.bkplus.android.ultis.setOnSingleClickListener
import com.pdf.reader.all.editor.R
import com.pdf.reader.all.editor.databinding.FragmentOnboardBinding
import timber.log.Timber
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardFragment : BaseFragmentNotRequireVM<FragmentOnboardBinding>() {

    @Inject
    lateinit var basePrefers: BasePrefers

    override val layoutId: Int
        get() = R.layout.fragment_onboard

    private var previousPosition = 0
    private var scrollingViewPager: Boolean = false
    private var adapter: BaseViewPagerAdapter? = null

    override fun setupUI() {
        super.setupUI()
        val fragmentList: ArrayList<BaseFragmentNotRequireVM<out ViewDataBinding>> = if(!BasePrefers.getPrefsInstance().native_onboard_fullscreen) arrayListOf(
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
            )
        ) else arrayListOf(
            OnboardChildFragment.newInstance(
                0,
                R.drawable.ob1,
                R.string.ob1_title,
                R.string.ob1_description
            ),
            NativeFullScreenFragment(),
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
            )
        )
        adapter = BaseViewPagerAdapter(childFragmentManager, lifecycle)
        adapter?.init(fragmentList)
        binding?.viewpagerOnboard?.adapter = adapter
        binding?.viewpagerOnboard?.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> tracking(EventTracking.onboarding_1_view)
                    1 -> tracking(EventTracking.onboarding_2_view)
                    2 -> tracking(EventTracking.onboarding_3_view)
                    3 -> tracking(EventTracking.onboarding_4_view)
                }
                val isFullScreen = BasePrefers.getPrefsInstance().native_onboard_fullscreen
                val shouldHide = isFullScreen && position == 1

                binding?.apply {
                    indicatorView.visibility = if (shouldHide) View.INVISIBLE else View.VISIBLE
                    continueButton.visibility = if (shouldHide) View.INVISIBLE else View.VISIBLE
                }
                if (position == fragmentList.size - 1) {
                    binding?.continueButton?.setText(R.string.get_started_btn)
                } else {
                    binding?.continueButton?.setText(R.string.next)
                }
            }

            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)
                when (state) {
                    ViewPager2.SCROLL_STATE_DRAGGING -> scrollingViewPager = true
                    ViewPager2.SCROLL_STATE_IDLE -> {
                        if (scrollingViewPager) {
                            val prevOB = "Ob${previousPosition + 1}"
                            val currentOB = "Ob${binding?.viewpagerOnboard?.currentItem?.plus(1)}"
                            Timber.d("Onboard Swipe $prevOB -> $currentOB")
                            if (previousPosition < binding?.viewpagerOnboard?.currentItem.orZero()) {
                                tracking("onboard_swipe_right")
                                tracking("onboard_swipe_$prevOB" + "_to_$currentOB")
                            } else if (previousPosition > binding?.viewpagerOnboard?.currentItem.orZero()) {
                                tracking("Onboard Swipe Left")
                                tracking("onboard_swipe_$prevOB" + "_to_$currentOB")
                            }
                        }
                        previousPosition = binding?.viewpagerOnboard?.currentItem.orZero()
                        scrollingViewPager = false
                    }

                    ViewPager2.SCROLL_STATE_SETTLING -> {}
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
                indicatorView.attachTo(viewpagerOnboard)
            }
        }
    }

    override fun setupListener() {
        super.setupListener()
        binding?.apply {
            continueButton.setOnSingleClickListener {
                when (viewpagerOnboard.currentItem) {
                    0 -> tracking(EventTracking.onboarding_1_next_click)
                    1 -> tracking(EventTracking.onboarding_2_next_click)
                    2 -> tracking(EventTracking.onboarding_3_next_click)
                    3 -> tracking(EventTracking.onboarding_4_get_start_click)
                }
                if (viewpagerOnboard.currentItem < ((adapter?.itemCount?.minus(1)) ?: 0)) {
                    viewpagerOnboard.currentItem += 1
                } else {
                    gotoWelcome()
                }
            }
        }
    }

    private fun gotoWelcome() {
        BasePrefers.getPrefsInstance().doneOnboard = true
        safeNavigate(OnboardFragmentDirections.actionOnboardFragmentToHomeFragment())
    }
}
