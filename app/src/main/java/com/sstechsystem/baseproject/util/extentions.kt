package com.sstechsystem.baseproject.util

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import android.text.TextUtils
import android.widget.EditText
import android.widget.TextView
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.FragmentActivity
import com.google.android.material.snackbar.Snackbar
import com.sstechsystem.baseproject.MainActivity
import com.sstechsystem.baseproject.R
import com.sstechsystem.baseproject.network.RequestError

fun <T> T?.defaultValue(default: T) = this ?: default


fun EditText.value() = text.toString().trim()

fun EditText.isEmpty() = text.toString().trim().isEmpty()

fun EditText.isNotEmpty() = text.toString().trim().isNotEmpty()

fun TextView.value() = text.toString().trim()

fun TextView.isEmpty() = text.toString().trim().isEmpty()

fun TextView.isNotEmpty() = text.toString().trim().isNotEmpty()

fun Context.isInternetConnected(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    cm.activeNetwork?.let { network ->
        cm.getNetworkCapabilities(network)?.let { cap ->
            if (cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return true
            }
        }
    }
    return false
}

fun Context.goToSettingScreenPopUp(sendAnyTwoParameterInterface: (title: String, flag: Boolean) -> Unit) {
    val dialog = AlertDialog.Builder(this)
    dialog.setMessage("You need to give some mandatory permissions to continue. Do you want to go to app settings?")
        .setPositiveButton("Yes") { _, _ ->
            sendAnyTwoParameterInterface("", true)

            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            val uri = Uri.fromParts("package", this.packageName, null)
            intent.data = uri
            startActivity(intent)
        }.setNegativeButton("Cancel") { _, _ ->
            sendAnyTwoParameterInterface("", false)
        }

    val alertDialog = dialog.create()

    alertDialog.setOnShowListener {
        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setTextColor(ContextCompat.getColor(this, R.color.black))

        alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
            .setTextColor(ContextCompat.getColor(this, R.color.black))
    }

    alertDialog.show()
}

fun FragmentActivity.showError(message: String): Snackbar {
    return Snackbar.make(window.decorView, message, Snackbar.LENGTH_SHORT).apply {
        setActionTextColor(Color.argb(0.5f, 0f, 0f, 0f))
        view.setBackgroundColor(Color.parseColor("#E53935"))
        val tv = view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)
        tv.maxLines = 5
        tv.ellipsize = TextUtils.TruncateAt.END
        tv.setOnClickListener {
            dismiss()
        }
        show()
    }
}

fun areNotificationsEnabled(context: Context?): Boolean {
    return NotificationManagerCompat.from(context!!).areNotificationsEnabled()
}

fun openNotificationSettings(context: Context) {
    val intent = Intent()
    intent.setAction("android.settings.APP_NOTIFICATION_SETTINGS")

    // for Android 5-7
    intent.putExtra("app_package", context.packageName)
    intent.putExtra("app_uid", context.applicationInfo.uid)

    // for Android 8 and above
    intent.putExtra("android.provider.extra.APP_PACKAGE", context.packageName)

    startActivity(context, intent, null)
}

fun Context.apiError(requestError: RequestError) {
    when (requestError) {
        is RequestError.NoInternetConnection -> {
            (this as MainActivity).showError(getString(R.string.no_internet_connection))
        }

        is RequestError.UnauthorizedAccess -> {
            (this as MainActivity).showError(getString(R.string.unauthorized))
            /*Logout if Single SignIn On is enabled*/
        }

        else -> {
            val message = when (requestError) {
                is RequestError.HostUnreachable -> {
                    getString(R.string.server_connect_error)
                }

                is RequestError.ConnectionTimeout -> {
                    getString(R.string.server_connection_timeout_error)
                }

                else -> {
                    getString(R.string.something_went_wrong)
                }
            }
            (this as MainActivity).showError(message = message)
        }
    }
}

