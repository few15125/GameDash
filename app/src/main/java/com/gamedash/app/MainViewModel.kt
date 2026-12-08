package com.gamedash.app

import androidx.lifecycle.ViewModel
import com.gamedash.app.data.DummyData
import com.gamedash.app.data.Game
import com.gamedash.app.data.GameProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {
    private val _games = MutableStateFlow(DummyData.games)
    val games: StateFlow<List<Game>> = _games.asStateFlow()

    private val _dynamicColor = MutableStateFlow(true)
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    fun setDynamicColor(value: Boolean) {
        _dynamicColor.value = value
    }

    fun setProfile(packageName: String, profile: GameProfile) {
        _games.update { list ->
            list.map { if (it.packageName == packageName) it.copy(profile = profile) else it }
        }
    }
}
