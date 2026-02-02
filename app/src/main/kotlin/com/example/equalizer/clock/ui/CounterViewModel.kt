// CounterViewModel.kt
package com.example.equalizer.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.equalizer.clock.ClockManager
import com.example.equalizer.clock.PlayerId



class CounterViewModel : ViewModel() {
    // Manager lives as long as the VM; cancelled automatically onCleared()
    val clock = ClockManager(viewModelScope)

    // Init block removed; initialization should happen via UI with correct names
}
