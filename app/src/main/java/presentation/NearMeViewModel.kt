package presentation

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed interface NearMeState {
    object Idle : NearMeState
    object Loading : NearMeState
    data class Success(val city: String) : NearMeState
    data class Error(val message: String) : NearMeState
}

class NearMeViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow<NearMeState>(NearMeState.Idle)
    val state: StateFlow<NearMeState> = _state

    fun onDenied() { _state.value = NearMeState.Error("Разрешение отклонено") }

    @SuppressLint("MissingPermission")
    fun load() {
        if (_state.value is NearMeState.Loading) return   // защита от двойного нажатия
        _state.value = NearMeState.Loading
        viewModelScope.launch {                           // переживает поворот экрана
            _state.value = try {
                val loc = currentLocation(getApplication())
                if (loc == null) {
                    NearMeState.Error("Не удалось определить местоположение. Включите геолокацию")
                } else {
                    val city = withContext(Dispatchers.IO) {
                        @Suppress("DEPRECATION")
                        Geocoder(getApplication(), Locale("ru"))
                            .getFromLocation(loc.latitude, loc.longitude, 1)
                            ?.firstOrNull()?.locality
                    }
                    if (city != null) NearMeState.Success(city) else NearMeState.Error("Город не найден")
                }
            } catch (e: SecurityException) { NearMeState.Error("Нет разрешения")
            } catch (e: IOException) { NearMeState.Error("Нет интернета")
            } catch (e: Exception) { NearMeState.Error("Ошибка определения местоположения") }
        }
    }


    @SuppressLint("MissingPermission")

    private suspend fun currentLocation(ctx: Context): Location? =
        suspendCancellableCoroutine { cont ->

            LocationServices.getFusedLocationProviderClient(ctx)
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
}