package com.sstechsystem.baseproject.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsetsController
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.CallSuper
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewbinding.ViewBinding
import com.sstechsystem.baseproject.MainActivity
import com.sstechsystem.baseproject.util.PermissionViewModel
import com.sstechsystem.baseproject.util.SessionManager
import com.sstechsystem.baseproject.util.ViewInflate
import com.sstechsystem.baseproject.util.goToSettingScreenPopUp
import com.sstechsystem.baseproject.util.isInternetConnected
import java.util.regex.Matcher
import java.util.regex.Pattern
import javax.inject.Inject


abstract class BaseFragment<VB : ViewBinding>(private val bindingReference: ViewInflate<VB>) :
    Fragment() {

    lateinit var binding: VB
    private lateinit var mStartActivityResult: ActivityResultLauncher<Intent>
    private lateinit var requestMultiplePermissions: ActivityResultLauncher<Array<String>>

    val permissionVM: PermissionViewModel by viewModels()
    private lateinit var permissionList: Array<String>
    private var showSettingView = true
    private var goToSetting = false

    private lateinit var forSocialMedia: ActivityResultLauncher<Intent>


    @Inject
    lateinit var sessionManager: SessionManager

    fun commonRuntimePermissions(permissionList: Array<String>, showSettingView: Boolean) {
        this.permissionList = permissionList
        this.showSettingView = showSettingView

        if (checkPermission())
            allowThePermission()
        else
            askForPermission()
    }

    private fun askForPermission() {
        requestMultiplePermissions.launch(permissionList)
    }

    fun launchIntent(intent: Intent) {
        mStartActivityResult.launch(intent)
    }

    @CallSuper
    override fun onCreateView(
        layoutInflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return if (::binding.isInitialized) {
            binding.root
        } else {
            binding = bindingReference.invoke(layoutInflater, container, false)
            setup()
            binding.root
        }
        requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT

    }



    @CallSuper
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            onBackPressedCallback
        )
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroyView() {
        onBackPressedCallback.remove()
        super.onDestroyView()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mStartActivityResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    permissionVM.onActivityResult(result)
                }
            }

        requestMultiplePermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                permissions.entries.forEach {
                    if (!it.value) {
                        if (shouldShowRequestPermissionRationale(it.key))
                            askForPermission()
                        else
                            if (showSettingView) {
                                goToSetting()
                            }
                        return@registerForActivityResult
                    }
                    allowThePermission()
                }
            }
    }

    private fun goToSetting() {
        (requireActivity() as MainActivity).goToSettingScreenPopUp { _, flag ->
            if (flag)
                goToSetting = true
            else {
                goToSetting = false
                goToSetting()
            }
        }
    }

    @CallSuper
    override fun onResume() {
        super.onResume()
        if (showSettingView) {
            if (goToSetting) {
                if (!checkPermission()) goToSetting()
                else allowThePermission()
            }
        }
    }

    private fun allowThePermission() {
        goToSetting = false
        permissionVM.allowPermission(true)
    }

    private fun checkPermission(): Boolean {
        var flag = false
        for (permission in permissionList) {
            if (ContextCompat.checkSelfPermission(
                    requireActivity(),
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                flag = false
                break
            } else {
                flag = true
            }
        }
        return flag
    }


    fun mainActivity() = (requireActivity() as MainActivity)

    fun isValidEmail(email: String): Boolean {
        val pattern: Pattern = Patterns.EMAIL_ADDRESS
        return pattern.matcher(email).matches()
    }

    fun isPhoneNumber(text: String?): Boolean {
        return if (!TextUtils.isEmpty(text)) {
            TextUtils.isDigitsOnly(text)
        } else {
            false
        }
    }

    fun isPhone(email: String): Boolean {
        val EMAIL_PATTERN = "^\\+?[0-9. ()-]{7,25}$"
        val pattern = Pattern.compile(EMAIL_PATTERN)
        val matcher: Matcher = pattern.matcher(email)
        return matcher.matches()
    }

    fun isValidPassword(password: String): Boolean {
        val pattern: Pattern = Pattern.compile("((?=.*[a-zA-Z])(?=.*\\d)(?=.*[@#$%!]).{8,40})")
        val matcher: Matcher = pattern.matcher(password)

        return matcher.matches()
    }

    fun setBlackStatusBar(isLightStatusBar: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            //SUPPORT after API 30
            requireActivity().window?.insetsController?.apply {
                if (isLightStatusBar) {
                    setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    )
                } else {
                    setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS)
                }
            }
        } else {
            //DEPRECATION after API 30
            @Suppress("DEPRECATION")
            requireActivity().window?.decorView?.apply {
                systemUiVisibility = if (isLightStatusBar) {
                    systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                } else {
                    systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
                }
            }
        }
    }

    private val onBackPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            onBackPressed()
        }
    }

    fun showKeyboard(view: View) {
        mainActivity().showKeyboard(view)
    }

    fun hideKeyboard(view: View) {
        mainActivity().hideKeyboard(view)
    }

    fun isInternetConnected(): Boolean = requireContext().isInternetConnected()

    abstract fun setup()

    open fun onBackPressed() {
        findNavController().navigateUp()
    }

}