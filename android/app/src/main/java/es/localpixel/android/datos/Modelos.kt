package es.localpixel.android.datos

data class Servicio(val id: Int, val nombre: String)

data class Pedido(
    val id: Int,
    val nombre: String,
    val dominioDeseado: String,
    val descripcion: String,
    val servicios: List<Servicio>,
)

class ErrorApi(val estado: Int, mensaje: String) : Exception(mensaje)
