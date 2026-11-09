package es.localpixel.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.localpixel.android.datos.Repositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoAcceso(
    val ocupado: Boolean = false,
    val error: String = "",
    val dentro: Boolean = false,
    val registro: Boolean = false,
    val registrado: Boolean = false,
)

class AccesoViewModel : ViewModel() {
    private val mutable = MutableStateFlow(EstadoAcceso())
    val estado = mutable.asStateFlow()

    fun cambiarModo() {
        if (!mutable.value.ocupado) mutable.value = EstadoAcceso(registro = !mutable.value.registro)
    }

    fun registrar(nombre: String, correo: String, password: String, confirmacion: String) {
        if (mutable.value.ocupado) return
        viewModelScope.launch {
            mutable.value = EstadoAcceso(ocupado = true, registro = true)
            try {
                Repositorio.registrar(nombre.trim(), correo.trim(), password, confirmacion)
                mutable.value = EstadoAcceso(registrado = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value = EstadoAcceso(registro = true, error = mensajeError(error))
            }
        }
    }

    fun entrar(correo: String, password: String) {
        if (mutable.value.ocupado) return
        viewModelScope.launch {
            mutable.value = EstadoAcceso(ocupado = true)
            try {
                Repositorio.entrar(correo.trim(), password)
                mutable.value = EstadoAcceso(dentro = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value = EstadoAcceso(error = mensajeError(error))
            }
        }
    }
}
