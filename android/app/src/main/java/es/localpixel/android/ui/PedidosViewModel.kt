package es.localpixel.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.localpixel.android.datos.ErrorApi
import es.localpixel.android.datos.Pedido
import es.localpixel.android.datos.Repositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoPedidos(
    val ocupado: Boolean = false,
    val pedidos: List<Pedido> = emptyList(),
    val error: String = "",
    val sinSesion: Boolean = false,
)

class PedidosViewModel : ViewModel() {
    private val mutable = MutableStateFlow(EstadoPedidos())
    val estado = mutable.asStateFlow()

    fun eliminar(id: Int) {
        if (mutable.value.ocupado) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(ocupado = true, error = "")
            try {
                Repositorio.eliminar(id)
                mutable.value =
                    mutable.value.copy(
                        ocupado = false,
                        pedidos = mutable.value.pedidos.filterNot { it.id == id },
                    )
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

    fun cargar() {
        if (mutable.value.ocupado) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(ocupado = true, error = "")
            try {
                mutable.value = EstadoPedidos(pedidos = Repositorio.pedidos())
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value =
                    EstadoPedidos(
                        error = mensajeError(error),
                        sinSesion = error is ErrorApi && error.estado == 401,
                    )
            }
        }
    }

    fun salir() {
        if (mutable.value.ocupado) return
        viewModelScope.launch {
            mutable.value = mutable.value.copy(ocupado = true)
            try {
                Repositorio.salir()
                mutable.value = EstadoPedidos(sinSesion = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutable.value =
                    EstadoPedidos(
                        error = mensajeError(error),
                        sinSesion = error is ErrorApi && error.estado == 401,
                    )
            }
        }
    }
}
