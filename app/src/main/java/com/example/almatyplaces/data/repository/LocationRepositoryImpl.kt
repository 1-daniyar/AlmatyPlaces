package com.example.almatyplaces.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import com.example.almatyplaces.domain.model.LocationException
import com.example.almatyplaces.domain.model.LocationFailure
import com.example.almatyplaces.domain.repository.LocationRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class LocationRepositoryImpl(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : LocationRepository {

    override suspend fun getCurrentCity(): String {
        try {
            val location = currentLocation()
                ?: throw LocationException(LocationFailure.Unavailable)
            val city = withContext(ioDispatcher) {
                @Suppress("DEPRECATION")
                Geocoder(context, Locale("ru"))
                    .getFromLocation(location.latitude, location.longitude, 1)
                    ?.firstOrNull()?.locality
            }
            return city ?: throw LocationException(LocationFailure.CityNotFound)
        } catch (e: CancellationException) {
            throw e
        } catch (e: LocationException) {
            throw e
        } catch (e: SecurityException) {
            throw LocationException(LocationFailure.NoPermission, e)
        } catch (e: IOException) {
            throw LocationException(LocationFailure.Network, e)
        } catch (e: Exception) {
            throw LocationException(LocationFailure.Unknown, e)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun currentLocation(): Location? = suspendCancellableCoroutine { cont ->
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resumeWithException(it) }
    }
}
