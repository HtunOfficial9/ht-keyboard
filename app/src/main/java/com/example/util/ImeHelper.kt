package com.example.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

object ImeHelper {
    private const val SERVICE_CLASS_NAME = "com.example.ime.HTKeyboardService"

    fun isHTKeyboardEnabled(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false
        val pkg = context.packageName
        return imm.enabledInputMethodList.any { info ->
            info.packageName == pkg && info.serviceName == SERVICE_CLASS_NAME
        }
    }

    fun isHTKeyboardSelected(context: Context): Boolean {
        val currentIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return false
        return currentIme.contains(context.packageName) && currentIme.contains("HTKeyboardService")
    }

    fun openInputMethodSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showInputMethodPicker(context: Context) {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }
}
