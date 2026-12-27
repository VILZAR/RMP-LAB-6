package com.example.dessertclicker.ui

import androidx.lifecycle.ViewModel
import com.example.dessertclicker.data.Datasource
import com.example.dessertclicker.model.Dessert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DessertViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DessertUiState())
    val uiState: StateFlow<DessertUiState> = _uiState.asStateFlow()

    fun onDessertClicked() {
        val state = _uiState.value
        val sold = state.dessertsSold + 1
        // Сначала берём цену проданного десерта, затем выбираем следующий.
        val revenue = state.revenue + state.currentDessert.price
        _uiState.value = DessertUiState(sold, revenue, determineDessertToShow(sold))
    }

    private fun determineDessertToShow(sold: Int): Dessert {
        var current = Datasource.dessertList.first()
        for (dessert in Datasource.dessertList) {
            if (sold < dessert.startProductionAmount) break
            current = dessert
        }
        return current
    }
}
