package es.localpixel.android.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.localpixel.android.datos.ErrorApi
import es.localpixel.android.datos.Pedido
import es.localpixel.android.datos.Repositorio
import es.localpixel.android.datos.Servicio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoFormulario(
    val ocupado: Boolean = true,
    val servicios: List<Servicio> = emptyList(),
    val error: String = "",
    val guardado: Boolean = false,
    val sinSesion: Boolean = false,
    val inicial: Pedido? = null,
    val listo: Boolean = false,
)

class PedidoViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    val pedidoId: Int? = savedStateHandle["pedidoId"]
    private val mutable = MutableStateFlow(EstadoFormulario())
    val estado = mutable.asStateFlow()

    init {
        cargarServicios()
    }

    fun cargarServicios() {
        viewModelScope.launch {
            mutable.value = EstadoFormulario()
            try {
                val servicios = Repositorio.servicios()
                val inicial = pedidoId?.let { Repositorio.pedido(it) }
                mutable.value =
                    EstadoFormulario(
                        ocupado = false,
                        servicios = servicios,
                        inicial = inicial,
                        listo = true,
                    )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value =
                    EstadoFormulario(
                        ocupado = false,
                        error = mensajeError(error),
                        sinSesion = error is ErrorApi && error.estado == 401,
                    )
            }
        }
    }

    fun guardar(nombre: String, dominio: String, descripcion: String, servicios: Set<Int>) {
        if (mutable.value.ocupado || !mutable.value.listo) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(ocupado = true, error = "")
            try {
                val id = pedidoId
                if (id == null) Repositorio.crear(nombre, dominio, descripcion, servicios)
                else Repositorio.modificar(id, nombre, dominio, descripcion, servicios)
                mutable.value = mutable.value.copy(ocupado = false, guardado = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value =
                    mutable.value.copy(
                        ocupado = false,
                        error = mensajeError(error),
                        sinSesion = error is ErrorApi && error.estado == 401,
                    )
            }
        }
    }
}
