package com.sstechsystem.baseproject

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.sstechsystem.baseproject.databinding.ActivityMainBinding
import com.sstechsystem.baseproject.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    private val inputMethodManager: InputMethodManager by lazy {
        getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    }

    private val binding: ActivityMainBinding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val navController: NavController by lazy {
        (supportFragmentManager.findFragmentById(R.id.mainNavigationHost) as NavHostFragment).navController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        lifecycleScope.launch(Dispatchers.IO) {
            delay(1000L)
            launch(Dispatchers.Main) {
                setupNavGraph()
            }
        }
    }

    fun showKeyboard(view: View) {
        view.requestFocus()
        view.postDelayed({
            inputMethodManager.showSoftInput(view, InputMethodManager.SHOW_FORCED)
        }, 200)
    }

    fun hideKeyboard(view: View) {
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun setupNavGraph() {
        navController.graph = navController.navInflater.inflate(R.navigation.main_nav).apply {
            if (sessionManager.getIsLogin()){
                setStartDestination(R.id.dashboard_nav_main)
            }else{
                setStartDestination(R.id.fragmentLogin)
            }
        }
    }
}