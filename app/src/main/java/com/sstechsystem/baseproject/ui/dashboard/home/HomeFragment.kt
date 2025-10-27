package com.sstechsystem.baseproject.ui.dashboard.home

import androidx.navigation.fragment.findNavController
import com.sstechsystem.baseproject.DashboardNavMainDirections
import com.sstechsystem.baseproject.base.BaseFragment
import com.sstechsystem.baseproject.databinding.FragmentHomeBinding

import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    override fun setup() {
        binding.home.text = "In Fragment"
        binding.home.setOnClickListener{
            parentFragment?.parentFragment?.findNavController()?.navigate(DashboardNavMainDirections.navigateToIn())
        }
    }
}