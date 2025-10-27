package com.sstechsystem.baseproject.ui.dashboard

import androidx.navigation.fragment.findNavController
import com.sstechsystem.baseproject.base.BaseFragment
import com.sstechsystem.baseproject.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class InFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    override fun setup() {
        binding.home.setOnClickListener{
            findNavController().navigateUp()
        }
    }
}