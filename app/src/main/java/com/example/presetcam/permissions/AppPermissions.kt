package com.example.presetcam.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object AppPermissions {

    const val CAMERA = Manifest.permission.CAMERA

    fun cameraGranted(context: Context): Boolean {

        return ContextCompat.checkSelfPermission(
            context,
            CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
}
