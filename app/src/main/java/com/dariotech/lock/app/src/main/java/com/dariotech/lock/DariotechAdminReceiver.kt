package com.dariotech.lock

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.app.admin.DevicePolicyManager
import android.content.ComponentName

class DariotechAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, DariotechAdminReceiver::class.java)
        try {
            dpm.setFactoryResetDisabled(admin, true)
            dpm.setSafeModeDisabled(admin, true)
            dpm.setUninstallBlocked(admin, context.packageName, true)
            dpm.setStatusBarDisabled(admin, true)
        } catch (e: Exception) {}
    }
}
