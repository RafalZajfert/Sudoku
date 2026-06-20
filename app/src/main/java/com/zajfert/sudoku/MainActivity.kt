package com.zajfert.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.zajfert.sudoku.di.AppModule
import com.zajfert.sudoku.presentation.SudokuViewModel
import com.zajfert.sudoku.ui.SudokuApp
import com.zajfert.sudoku.ui.theme.SudokuTheme

class MainActivity : ComponentActivity() {
    private val appModule by lazy { AppModule(applicationContext) }
    private val viewModel by viewModels<SudokuViewModel> {
        SudokuViewModel.factory(appModule)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuTheme {
                SudokuApp(viewModel = viewModel)
            }
        }
    }
}
