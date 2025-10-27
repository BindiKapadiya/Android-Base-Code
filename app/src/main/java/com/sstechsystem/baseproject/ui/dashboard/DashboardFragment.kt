package com.sstechsystem.baseproject.ui.dashboard

import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.navigation.NavigationView
import com.sstechsystem.baseproject.R
import com.sstechsystem.baseproject.base.BaseFragment
import com.sstechsystem.baseproject.databinding.FragmentDashboardBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class DashboardFragment : BaseFragment<FragmentDashboardBinding>(FragmentDashboardBinding::inflate),
    NavigationView.OnNavigationItemSelectedListener {

    private lateinit var navChildController: NavController

    override fun setup() {
        binding.dashboardNavigationHost.post {
            binding.bottomNavigation.itemIconTintList = null
            binding.bottomNavigation.itemRippleColor = null
            navChildController = binding.dashboardNavigationHost.findNavController()
            binding.bottomNavigation.setupWithNavController(navChildController)
            setupNavigation()
        }
        setClickEvent()
    }

    private fun setupNavigation(){
        navChildController = binding.dashboardNavigationHost.findNavController()
        val appCompatActivity = requireActivity() as AppCompatActivity
        appCompatActivity.setSupportActionBar(binding.toolbar)

        NavigationUI.setupActionBarWithNavController(appCompatActivity, navChildController, binding.drawerLayout)
        NavigationUI.setupWithNavController(binding.navigationView, navChildController);
        binding.navigationView.setNavigationItemSelectedListener(this)
    }

    private fun setClickEvent(){

    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        binding.drawerLayout.closeDrawers()
        return NavigationUI.onNavDestinationSelected(item, navChildController) || super.onOptionsItemSelected(item)
    }
}