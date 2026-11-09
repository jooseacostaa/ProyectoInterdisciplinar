package es.localpixel.android.ui

import es.localpixel.android.datos.ErrorApi

internal fun mensajeError(error: Exception): String =
    if (error is ErrorApi) error.message.orEmpty()
    else
        "No se pudo conectar. Comprueba la conexión y vuelve a consultar tus pedidos antes de repetir la operación."
