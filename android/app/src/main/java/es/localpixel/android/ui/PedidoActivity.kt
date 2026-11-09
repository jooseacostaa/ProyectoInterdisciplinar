package es.localpixel.android.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import es.localpixel.android.R

class PedidoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val modelo = ViewModelProvider(this)[PedidoViewModel::class.java]
        setContent {
            MaterialTheme {
                val estado by modelo.estado.collectAsState()
                LaunchedEffect(estado.guardado, estado.sinSesion) {
                    if (estado.sinSesion) {
                        startActivity(
                            Intent(this@PedidoActivity, AccesoActivity::class.java)
                                .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                )
                        )
                    } else if (estado.guardado) {
                        finish()
                    }
                }
                var nombre by rememberSaveable { mutableStateOf("") }
                var dominio by rememberSaveable { mutableStateOf("") }
                var descripcion by rememberSaveable { mutableStateOf("") }
                var seleccion by rememberSaveable { mutableStateOf(emptyList<Int>()) }
                var incompleto by rememberSaveable { mutableStateOf(false) }
                var inicializado by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(estado.inicial) {
                    val inicial = estado.inicial
                    if (inicial != null && !inicializado) {
                        nombre = inicial.nombre
                        dominio = inicial.dominioDeseado
                        descripcion = inicial.descripcion
                        seleccion = inicial.servicios.map { it.id }
                        inicializado = true
                    }
                }
                Surface(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.safeDrawingPadding()
                            .imePadding()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            stringResource(
                                if (modelo.pedidoId == null) R.string.nuevo else R.string.editar
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        OutlinedTextField(
                            nombre,
                            { if (it.length <= 100) nombre = it },
                            label = { Text(stringResource(R.string.nombre)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !estado.ocupado,
                        )
                        OutlinedTextField(
                            dominio,
                            { if (it.length <= 253) dominio = it },
                            label = { Text(stringResource(R.string.dominio)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !estado.ocupado,
                            singleLine = true,
                        )
                        OutlinedTextField(
                            descripcion,
                            { if (it.length <= 1000) descripcion = it },
                            label = { Text(stringResource(R.string.descripcion)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !estado.ocupado,
                            minLines = 3,
                        )
                        Text(stringResource(R.string.servicios))
                        estado.servicios.forEach { servicio ->
                            Row(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .toggleable(
                                            value = servicio.id in seleccion,
                                            enabled = !estado.ocupado,
                                            role = Role.Checkbox,
                                            onValueChange = { marcado ->
                                                seleccion =
                                                    if (marcado) seleccion + servicio.id
                                                    else seleccion - servicio.id
                                            },
                                        ),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = servicio.id in seleccion, onCheckedChange = null)
                                Text(servicio.nombre)
                            }
                        }
                        if (estado.ocupado) CircularProgressIndicator()
                        if (estado.error.isNotEmpty())
                            Text(estado.error, color = MaterialTheme.colorScheme.error)
                        if (incompleto)
                            Text(
                                stringResource(R.string.datos_obligatorios),
                                color = MaterialTheme.colorScheme.error,
                            )
                        if (!estado.ocupado && (!estado.listo || estado.servicios.isEmpty())) {
                            if (estado.servicios.isEmpty())
                                Text(stringResource(R.string.sin_servicios))
                            TextButton(onClick = modelo::cargarServicios) {
                                Text(stringResource(R.string.actualizar))
                            }
                        }
                        Button(
                            enabled =
                                !estado.ocupado &&
                                    estado.listo &&
                                    (modelo.pedidoId == null || inicializado) &&
                                    estado.servicios.isNotEmpty(),
                            onClick = {
                                incompleto =
                                    nombre.isBlank() ||
                                        dominio.isBlank() ||
                                        descripcion.isBlank() ||
                                        seleccion.isEmpty()
                                if (!incompleto)
                                    modelo.guardar(nombre, dominio, descripcion, seleccion.toSet())
                            },
                        ) {
                            Text(stringResource(R.string.guardar))
                        }
                        TextButton(enabled = !estado.ocupado, onClick = { finish() }) {
                            Text(stringResource(R.string.cancelar))
                        }
                    }
                }
            }
        }
    }
}
