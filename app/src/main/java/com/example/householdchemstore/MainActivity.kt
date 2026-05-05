package com.example.householdchemstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.householdchemstore.data.CartRepository
import com.example.householdchemstore.data.local.AppDatabase
import com.example.householdchemstore.ui.ChemStoreApp
import com.example.householdchemstore.ui.ChemStoreViewModel
import com.example.householdchemstore.ui.ChemStoreViewModelFactory
import com.example.householdchemstore.ui.theme.HouseholdChemStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cartRepository = CartRepository(AppDatabase.getInstance(this).cartDao())
        enableEdgeToEdge()
        setContent {
            HouseholdChemStoreTheme {
                val appViewModel: ChemStoreViewModel = viewModel(
                    factory = ChemStoreViewModelFactory(cartRepository)
                )
                ChemStoreApp(viewModel = appViewModel)
            }
        }
    }
}
