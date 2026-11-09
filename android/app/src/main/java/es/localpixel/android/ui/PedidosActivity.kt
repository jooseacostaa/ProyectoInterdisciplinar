package es.localpixel.android.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import es.localpixel.android.R
import es.localpixel.android.databinding.ActivityPedidosBinding
import kotlinx.coroutines.launch

class PedidosActivity : ComponentActivity() {
    private lateinit var modelo: PedidosViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vista = ActivityPedidosBinding.inflate(layoutInflater)
        setContentView(vista.root)
        aplicarMargenes(vista.contenido)
        modelo = ViewModelProvider(this)[PedidosViewModel::class.java]
        vista.nuevo.setOnClickListener { startActivity(Intent(this, PedidoActivity::class.java)) }
        vista.actualizar.setOnClickListener { modelo.cargar() }
        vista.salir.setOnClickListener { modelo.salir() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                modelo.estado.collect { estado ->
                    if (estado.sinSesion) {
                        startActivity(
                            Intent(this@PedidosActivity, AccesoActivity::class.java)
                                .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                )
                        )
                        return@collect
                    }
                    vista.progreso.isVisible = estado.ocupado
                    vista.actualizar.isEnabled = !estado.ocupado
                    vista.nuevo.isEnabled = !estado.ocupado
                    vista.salir.isEnabled = !estado.ocupado
                    vista.mensaje.text = estado.error
                    if (!estado.ocupado && estado.error.isEmpty() && estado.pedidos.isEmpty()) {
                        vista.mensaje.setText(R.string.vacio)
                    }
                    vista.listado.removeAllViews()
                    estado.pedidos.forEach { pedido ->
                        val tarjeta =
                            LinearLayout(this@PedidosActivity).apply {
                                orientation = LinearLayout.VERTICAL
                                val espacio = (16 * resources.displayMetrics.density).toInt()
                                setPadding(0, espacio, 0, espacio)
                            }
                        listOf(
                                pedido.nombre,
                                getString(R.string.dominio_pedido, pedido.dominioDeseado),
                                pedido.descripcion,
                                getString(
                                    R.string.servicios_pedido,
                                    pedido.servicios.joinToString(", ") { it.nombre },
                                ),
                            )
                            .forEach { texto ->
                                tarjeta.addView(
                                    TextView(this@PedidosActivity).apply {
                                        text = texto
                                        textSize = 18f
                                        setTextIsSelectable(true)
                                    }
                                )
                            }
                        tarjeta.addView(
                            Button(this@PedidosActivity).apply {
                                setText(R.string.editar)
                                contentDescription =
                                    getString(R.string.editar_nombre, pedido.nombre)
                                isEnabled = !estado.ocupado
                                setOnClickListener {
                                    startActivity(
                                        Intent(this@PedidosActivity, PedidoActivity::class.java)
                                            .putExtra("pedidoId", pedido.id)
                                    )
                                }
                            }
                        )
                        tarjeta.addView(
                            Button(this@PedidosActivity).apply {
                                setText(R.string.eliminar)
                                contentDescription =
                                    getString(R.string.eliminar_nombre, pedido.nombre)
                                isEnabled = !estado.ocupado
                                setOnClickListener {
                                    AlertDialog.Builder(this@PedidosActivity)
                                        .setMessage(
                                            getString(R.string.confirmar_borrado, pedido.nombre)
                                        )
                                        .setNegativeButton(R.string.cancelar, null)
                                        .setPositiveButton(R.string.eliminar) { _, _ ->
                                            modelo.eliminar(pedido.id)
                                        }
                                        .show()
                                }
                            }
                        )
                        vista.listado.addView(tarjeta)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        modelo.cargar()
    }
}
