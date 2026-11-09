package es.localpixel.android.datos

import es.localpixel.android.BuildConfig
import java.net.CookieManager
import java.net.CookiePolicy
import java.net.HttpURLConnection
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object Repositorio {
    private val cookies = CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER)

    suspend fun entrar(correo: String, password: String) {
        solicitar("/sesion", "POST", JSONObject().put("correo", correo).put("password", password))
    }

    suspend fun registrar(nombre: String, correo: String, password: String, confirmacion: String) {
        solicitar(
            "/sesion/registro",
            "POST",
            JSONObject()
                .put("nombre", nombre)
                .put("correo", correo)
                .put("password", password)
                .put("confirmacion", confirmacion),
        )
    }

    suspend fun salir() {
        solicitar("/sesion", "DELETE")
        cookies.cookieStore.removeAll()
    }

    suspend fun pedidos(): List<Pedido> {
        val lista = JSONArray(solicitar("/pedidos"))
        return List(lista.length()) { indice ->
            val fila = lista.getJSONObject(indice)
            Pedido(
                fila.getInt("id"),
                fila.getString("nombre"),
                fila.getString("dominioDeseado"),
                fila.getString("descripcion"),
                leerServicios(fila.getJSONArray("servicios")),
            )
        }
    }

    suspend fun servicios(): List<Servicio> = leerServicios(JSONArray(solicitar("/servicios")))

    suspend fun pedido(id: Int): Pedido {
        val fila = JSONObject(solicitar("/pedidos/$id"))
        return Pedido(
            fila.getInt("id"),
            fila.getString("nombre"),
            fila.getString("dominioDeseado"),
            fila.getString("descripcion"),
            leerServicios(fila.getJSONArray("servicios")),
        )
    }

    suspend fun eliminar(id: Int) {
        solicitar("/pedidos/$id", "DELETE")
    }

    suspend fun modificar(
        id: Int,
        nombre: String,
        dominio: String,
        descripcion: String,
        ids: Set<Int>,
    ) {
        solicitar("/pedidos/$id", "PUT", datosPedido(nombre, dominio, descripcion, ids))
    }

    suspend fun crear(nombre: String, dominio: String, descripcion: String, ids: Set<Int>) {
        solicitar("/pedidos", "POST", datosPedido(nombre, dominio, descripcion, ids))
    }

    private fun datosPedido(
        nombre: String,
        dominio: String,
        descripcion: String,
        ids: Set<Int>,
    ): JSONObject =
        JSONObject()
            .put("nombre", nombre)
            .put("dominioDeseado", dominio)
            .put("descripcion", descripcion)
            .put("servicioIds", JSONArray(ids.toList()))

    private fun leerServicios(lista: JSONArray): List<Servicio> =
        List(lista.length()) { indice ->
            val fila = lista.getJSONObject(indice)
            Servicio(fila.getInt("id"), fila.getString("nombre"))
        }

    private suspend fun solicitar(
        ruta: String,
        metodo: String = "GET",
        datos: JSONObject? = null,
    ): String =
        withContext(Dispatchers.IO) {
            val uri = URI(BuildConfig.API_URL + ruta)
            val conexion = uri.toURL().openConnection() as HttpURLConnection
            try {
                conexion.requestMethod = metodo
                conexion.connectTimeout = 10_000
                conexion.readTimeout = 10_000
                conexion.instanceFollowRedirects = false
                cookies.get(uri, emptyMap()).forEach { (nombre, valores) ->
                    conexion.setRequestProperty(nombre, valores.joinToString("; "))
                }
                if (datos != null) {
                    conexion.doOutput = true
                    conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    conexion.outputStream.use {
                        it.write(datos.toString().toByteArray(Charsets.UTF_8))
                    }
                }
                val estado = conexion.responseCode
                cookies.put(uri, conexion.headerFields.filterKeys { it != null })
                val flujo = if (estado in 200..299) conexion.inputStream else conexion.errorStream
                val cuerpo = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (estado !in 200..299) {
                    val mensaje =
                        if (cuerpo.startsWith("{")) {
                            JSONObject(cuerpo)
                                .optString("mensaje", "No se pudo completar la solicitud.")
                        } else "No se pudo completar la solicitud."
                    throw ErrorApi(estado, mensaje)
                }
                cuerpo
            } finally {
                conexion.disconnect()
            }
        }
}
