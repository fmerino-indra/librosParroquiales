package org.fmm.librosparroquiales.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
//import androidx.compose.ui.window.exitApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.fmm.librosparroquiales.common.service.AddressService
import org.fmm.librosparroquiales.common.service.BaptismRequestService
import org.fmm.librosparroquiales.common.service.PersonService
import org.springframework.boot.WebApplicationType
import org.springframework.boot.builder.SpringApplicationBuilder
import org.springframework.context.ConfigurableApplicationContext
import java.awt.Desktop
import java.util.Arrays

fun main(args: Array<String>) {
    val activeProfile = System.getProperty("spring.profiles.active", "h2")
    application {
        var springContext by remember { mutableStateOf<ConfigurableApplicationContext?>(null) }
        var mainController by remember { mutableStateOf<MainLayoutController?>(null) }
        var startupError by remember { mutableStateOf<String?>(null) }
        var starting by remember { mutableStateOf(false) }
        var firstH2Setup by remember {
            mutableStateOf(activeProfile == "h2" && ComposeH2DatabaseSetup.isFirstSetup())
        }
        val scope = rememberCoroutineScope()

        fun startApplication(masterPassword: CharArray? = null) {
            if (starting) return
            starting = true
            startupError = null
            scope.launch {
                try {
                    val initialized = withContext(Dispatchers.IO) {
                        val datasourceProperties = if (activeProfile == "h2") {
                            ComposeH2DatabaseSetup.prepareDatasourceProperties(
                                masterPassword ?: throw IllegalStateException("Falta la contraseña maestra."),
                            )
                        } else {
                            emptyMap<String, Any>()
                        }
                        val context = SpringApplicationBuilder(ComposeSpringConfiguration::class.java)
                            .web(WebApplicationType.NONE)
                            .profiles(activeProfile)
                            .properties(datasourceProperties)
                            .run(*args)
                        try {
                            val controller = MainLayoutController(
                                DashboardController(context.getBean(BaptismRequestService::class.java)),
                                BaptismFormController(
                                    context.getBean(BaptismRequestService::class.java),
                                    context.getBean(PersonService::class.java),
                                    context.getBean(AddressService::class.java),
                                ),
                                BaptismCertificateController(
                                    context.getBean(BaptismRequestService::class.java),
                                    Desktop.isDesktopSupported(),
                                ),
                            )
                            context to controller
                        } catch (exception: Exception) {
                            context.close()
                            throw exception
                        }
                    }
                    springContext = initialized.first
                    mainController = initialized.second
                } catch (exception: Exception) {
                    startupError = exception.message ?: "No se pudo iniciar la aplicación."
                    if (activeProfile == "h2") {
                        firstH2Setup = ComposeH2DatabaseSetup.isFirstSetup()
                    }
                } finally {
                    masterPassword?.let { Arrays.fill(it, '\u0000') }
                    starting = false
                }
            }
        }

        LaunchedEffect(activeProfile) {
            if (activeProfile != "h2") startApplication()
        }

        Window(
            onCloseRequest = {
                springContext?.close()
                exitApplication()
            },
            title = "Libros Parroquiales",
        ) {
            MaterialTheme {
                when {
                    mainController != null -> MainLayout(mainController!!)
                    starting -> StartupMessage("Cargando aplicación y base de datos...")
                    activeProfile == "h2" -> ComposeMasterPasswordScreen(
                        firstSetup = firstH2Setup,
                        error = startupError,
                        onSubmit = ::startApplication,
                        onCancel = ::exitApplication,
                    )
                    startupError != null -> StartupFailure(startupError!!) { exitApplication() }
                    else -> StartupMessage("Cargando aplicación y base de datos...")
                }
            }
        }
    }
}
