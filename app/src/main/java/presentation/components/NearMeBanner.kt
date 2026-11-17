package presentation.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.androidx.compose.koinViewModel
import presentation.NearMeState
import presentation.NearMeViewModel

@Composable

fun NearMeBanner(vm: NearMeViewModel = koinViewModel()) {
    val state by vm.state.collectAsState()
    var asking by rememberSaveable { mutableStateOf(false) }   // защита от двойного тапа на диалоге

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        asking = false
        if (granted) vm.load() else vm.onDenied()
    }
    val onClick = {
        if (!asking && state !is NearMeState.Loading) {
            asking = true
            launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        when (val s = state) {
            NearMeState.Idle -> TextButton(onClick = onClick) { Text("Узнать мой город") }
            NearMeState.Loading -> Text("Определяем...")
            is NearMeState.Success -> Text("Вы в городе: ${s.city}")
            is NearMeState.Error -> {
                Text(s.message)
                TextButton(onClick = onClick) { Text("Повторить") }
            }
        }
    }
}