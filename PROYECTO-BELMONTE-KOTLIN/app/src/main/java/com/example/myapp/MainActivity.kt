
package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.myapp.data.remote.Sesion
import com.example.myapp.navigation.AppNavigation
import com.example.myapp.ui.theme.MyAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Sesion.iniciar(this)

        setContent {
            MyAppTheme {
                AppNavigation()
            }
        }
    }
}
