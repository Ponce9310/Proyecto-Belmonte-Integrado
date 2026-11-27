package com.example.myapp.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapp.data.entity.SolicitudTraslado
import com.example.myapp.view.AdministradorScreen
import com.example.myapp.view.ConductorScreen
import com.example.myapp.view.ConsultarSolicitudesScreen
import com.example.myapp.view.ConfirmacionTrasladoScreen
import com.example.myapp.view.GestionUsuariosScreen
import com.example.myapp.view.ReportesScreen
import com.example.myapp.view.HistorialScreen
import com.example.myapp.view.UbicacionesScreen
import com.example.myapp.view.HomeScreen
import com.example.myapp.view.LoginScreen
import com.example.myapp.view.PasajeroScreen
import com.example.myapp.view.QrConductorScreen
import com.example.myapp.view.RegistroScreen
import com.example.myapp.view.SolicitudTrasladoScreen
import com.example.myapp.viewmodel.SolicitudTrasladoViewModel
import com.example.myapp.data.remote.Sesion
import com.example.myapp.viewmodel.SolicitudTrasladoViewModelFactory
import kotlinx.coroutines.launch

private const val QR_CONDUCTOR = "qr_conductor"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    var nombreUsuario by rememberSaveable { mutableStateOf("") }
    var origen by rememberSaveable { mutableStateOf("") }
    var destino by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }
    var hora by rememberSaveable { mutableStateOf("") }
    var numeroVuelo by rememberSaveable { mutableStateOf("") }

    val solicitudViewModel: SolicitudTrasladoViewModel = viewModel(
        factory = SolicitudTrasladoViewModelFactory()
    )

    // Muestra los errores del backend (asignación o cambio de estado rechazado, sin conexión, etc.)
    val context = LocalContext.current
    val mensaje by solicitudViewModel.mensaje.collectAsState(initial = null)
    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            solicitudViewModel.mensajeMostrado()
        }
    }

    // Al cerrar sesión se borra el usuario, el token y los datos en pantalla.
    fun limpiarSesion() {
        nombreUsuario = ""
        Sesion.cerrar()
        solicitudViewModel.limpiar()
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onCrearCuentaClick = {
                    navController.navigate(Routes.REGISTRO)
                },
                onLoginSuccess = { nombre, rol ->
                    nombreUsuario = nombre

                    val rutaDestino = when (rol) {
                        "Administrador" -> Routes.ADMIN
                        "Conductor" -> Routes.CONDUCTOR
                        else -> Routes.PASAJERO
                    }

                    navController.navigate(rutaDestino) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.REGISTRO) {
            RegistroScreen(
                onRegistroExitoso = {
                    Toast.makeText(
                        context,
                        "Cuenta creada. Ahora puedes iniciar sesión",
                        Toast.LENGTH_LONG
                    ).show()
                    navController.popBackStack()
                },
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PASAJERO) {
            PasajeroScreen(
                onSolicitarClick = {
                    navController.navigate(Routes.SOLICITAR_TRASLADO)
                },
                onConsultarClick = {
                    navController.navigate(Routes.CONSULTAR_SOLICITUDES)
                },
                onCerrarSesionClick = {
                    limpiarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(QR_CONDUCTOR) {
            QrConductorScreen(
                onConfirmar = {
                    navController.popBackStack()
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onPasajeroClick = {
                    navController.navigate(Routes.SOLICITAR_TRASLADO)
                },
                onAdminClick = {
                    navController.navigate(Routes.ADMIN)
                },
                onConductorClick = {
                    navController.navigate(Routes.CONDUCTOR)
                }
            )
        }

        composable(Routes.ADMIN) {
            AdministradorScreen(
                viewModel = solicitudViewModel,
                onUsuariosClick = { navController.navigate(Routes.GESTION_USUARIOS) },
                onReportesClick = { navController.navigate(Routes.REPORTES) },
                onHistorialClick = { navController.navigate(Routes.HISTORIAL) },
                onUbicacionesClick = { navController.navigate(Routes.UBICACIONES) },
                onVolverClick = {
                    limpiarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.REPORTES) {
            ReportesScreen(onVolverClick = { navController.popBackStack() })
        }

        composable(Routes.HISTORIAL) {
            HistorialScreen(onVolverClick = { navController.popBackStack() })
        }

        composable(Routes.UBICACIONES) {
            UbicacionesScreen(onVolverClick = { navController.popBackStack() })
        }

        composable(Routes.GESTION_USUARIOS) {
            GestionUsuariosScreen(
                usuarioActual = nombreUsuario,
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.CONDUCTOR) {
            ConductorScreen(
                viewModel = solicitudViewModel,
                nombreConductor = nombreUsuario,
                onVolverClick = {
                    limpiarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.SOLICITAR_TRASLADO) {
            SolicitudTrasladoScreen(
                solicitudViewModel = solicitudViewModel,
                onConfirmarClick = { o, d, f, h, vuelo ->
                    origen = o
                    destino = d
                    fecha = f
                    hora = h
                    numeroVuelo = vuelo

                    navController.navigate(Routes.CONFIRMAR_TRASLADO)
                },
                onVolverClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.CONFIRMAR_TRASLADO) {
            ConfirmacionTrasladoScreen(
                origen = origen,
                destino = destino,
                fecha = fecha,
                hora = hora,
                numeroVuelo = numeroVuelo,
                onConfirmar = { resultado ->
                    scope.launch {
                        try {
                            solicitudViewModel.guardarSolicitud(
                                SolicitudTraslado(
                                    origen = origen,
                                    destino = destino,
                                    fecha = fecha,
                                    hora = hora,
                                    numeroVuelo = numeroVuelo,
                                    solicitanteUsuario = nombreUsuario
                                )
                            )
                            resultado(true)
                        } catch (e: Exception) {
                            resultado(false)
                        }
                    }
                },
                onVolver = {
                    navController.popBackStack()
                },
                onConsultar = {
                    origen = ""
                    destino = ""
                    fecha = ""
                    hora = ""
                    numeroVuelo = ""

                    navController.navigate(Routes.CONSULTAR_SOLICITUDES) {
                        popUpTo(Routes.SOLICITAR_TRASLADO) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.CONSULTAR_SOLICITUDES) {
            ConsultarSolicitudesScreen(
                viewModel = solicitudViewModel,
                usuarioActual = nombreUsuario,
                onVolverClick = {
                    navController.popBackStack()
                },
                onEscanearQrClick = {
                    navController.navigate(QR_CONDUCTOR)
                }
            )
        }
    }
}