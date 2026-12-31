package com.powerly.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import com.powerly.logging.AppLog
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.annotation.Single
import kotlin.coroutines.resume

@Single(binds = [UserLocationProvider::class])
internal class AndroidUserLocationProvider(private val context: Context) : UserLocationProvider {

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    override val permissionGranted: Boolean
        get() = isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ||
                isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)

    override val serviceEnabled: Boolean
        get() {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            return LocationManagerCompat.isLocationEnabled(manager)
        }

    @SuppressLint("MissingPermission")
    override suspend fun requestPhysicalLocation(): DeviceLocation? {
        AppLog.i(TAG, "requestPhysicalLocation")
        return fusedLocationClient.lastLocation.await()
    }

    @SuppressLint("MissingPermission")
    override suspend fun requestUpdatedPhysicalLocation(): DeviceLocation? {
        AppLog.i(TAG, "requestUpdatedPhysicalLocation")
        val cancellation = CancellationTokenSource()
        return fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
            .await(onCancel = cancellation::cancel)
    }

    private fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private suspend fun Task<Location>.await(onCancel: () -> Unit = {}): DeviceLocation? =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { onCancel() }
            addOnCompleteListener { task ->
                task.exception?.let { AppLog.e(TAG, "can't get the location", it) }
                val location: Location? = if (task.isSuccessful) task.result else null
                continuation.resume(location?.let { DeviceLocation(it.latitude, it.longitude) })
            }
        }

    private companion object {
        const val TAG = "LOCATION_MANAGER"
    }
}
