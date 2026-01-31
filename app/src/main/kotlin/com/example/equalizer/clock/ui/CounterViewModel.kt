// CounterViewModel.kt
package com.example.equalizer.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.equalizer.clock.ClockManager
import com.example.equalizer.clock.PlayerId



class CounterViewModel : ViewModel() {
    // Manager lives as long as the VM; cancelled automatically onCleared()
    val clock = ClockManager(viewModelScope)

    init {
        // One-time initialization: sets player names + structure.
        clock.initialize(
            aName = "Béa",
            bName = "François",
            start = PlayerId.A
        )
    }
}
