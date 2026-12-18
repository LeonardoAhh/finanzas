package com.leo.finanzas.seguridad

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi

/** Si el teléfono puede pedir huella, rostro o su bloqueo de pantalla. */
enum class Disponibilidad {
    DISPONIBLE,

    /** El teléfono no tiene PIN, patrón ni contraseña: no hay con qué desbloquear. */
    SIN_BLOQUEO_DE_PANTALLA,

    /** Android 9 o anterior: la app no ofrece el bloqueo ahí. */
    NO_COMPATIBLE,
}

/**
 * Pide huella, rostro o el PIN, patrón o contraseña del teléfono con el diálogo propio de Android.
 * Sin librerías: usa BiometricPrompt del sistema, desde Android 10. La app nunca ve la huella ni el
 * PIN; Android solo le dice si se confirmó o no.
 */
class Autenticador(private val activity: Activity) {

    /** true mientras el diálogo del sistema está abierto, para no volver a bloquear por él. */
    var autenticando = false
        private set

    fun disponibilidad(): Disponibilidad {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return Disponibilidad.NO_COMPATIBLE
        val keyguard = activity.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!keyguard.isDeviceSecure) return Disponibilidad.SIN_BLOQUEO_DE_PANTALLA
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val biometria = activity.getSystemService(BiometricManager::class.java)
            val resultado = biometria?.canAuthenticate(AUTENTICADORES)
            if (resultado != null && resultado != BiometricManager.BIOMETRIC_SUCCESS) {
                return Disponibilidad.SIN_BLOQUEO_DE_PANTALLA
            }
        }
        return Disponibilidad.DISPONIBLE
    }

    /** Muestra el diálogo del sistema. [alTerminar] recibe true solo si se confirmó. */
    fun pedir(titulo: String, subtitulo: String, alTerminar: (Boolean) -> Unit) {
        if (autenticando) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || disponibilidad() != Disponibilidad.DISPONIBLE) {
            alTerminar(false)
            return
        }
        mostrarDialogo(titulo, subtitulo, alTerminar)
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun mostrarDialogo(titulo: String, subtitulo: String, alTerminar: (Boolean) -> Unit) {
        val constructor = BiometricPrompt.Builder(activity)
            .setTitle(titulo)
            .setSubtitle(subtitulo)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            constructor.setAllowedAuthenticators(AUTENTICADORES)
        } else {
            @Suppress("DEPRECATION")
            constructor.setDeviceCredentialAllowed(true)
        }
        autenticando = true
        constructor.build().authenticate(
            CancellationSignal(),
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    autenticando = false
                    alTerminar(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Incluye cancelar o tocar fuera. Un intento fallido no llega aquí: el diálogo
                    // sigue abierto y deja intentar de nuevo.
                    autenticando = false
                    alTerminar(false)
                }
            },
        )
    }

    private companion object {
        /** Huella o rostro, o el bloqueo de pantalla del teléfono como respaldo. */
        const val AUTENTICADORES =
            BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    }
}
