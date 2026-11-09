package es.localpixel.android.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import es.localpixel.android.R
import es.localpixel.android.databinding.ActivityAccesoBinding
import kotlinx.coroutines.launch

class AccesoActivity : ComponentActivity() {
    private lateinit var vista: ActivityAccesoBinding
    private lateinit var modelo: AccesoViewModel
    private val permisoRed =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) enviar() else vista.mensaje.setText(R.string.permiso_red)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vista = ActivityAccesoBinding.inflate(layoutInflater)
        setContentView(vista.root)
        aplicarMargenes(vista.contenido)
        modelo = ViewModelProvider(this)[AccesoViewModel::class.java]
        vista.entrar.setOnClickListener {
            val registro = modelo.estado.value.registro
            if (vista.correo.text.isNullOrBlank() || vista.password.text.isNullOrEmpty()) {
                vista.mensaje.setText(R.string.credenciales_obligatorias)
            } else if (
                registro &&
                    (vista.nombre.text.isNullOrBlank() ||
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                vista.correo.text.toString().trim()
                            )
                            .matches() ||
                        vista.password.text.length < 8 ||
                        vista.password.text.toString() != vista.confirmacion.text.toString())
            ) {
                vista.mensaje.setText(R.string.registro_invalido)
            } else {
                if (
                    Build.VERSION.SDK_INT >= 37 &&
                        ContextCompat.checkSelfPermission(
                            this,
                            "android.permission.ACCESS_LOCAL_NETWORK",
                        ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permisoRed.launch("android.permission.ACCESS_LOCAL_NETWORK")
                } else {
                    enviar()
                }
            }
        }
        vista.cambiarModo.setOnClickListener { modelo.cambiarModo() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                modelo.estado.collect { estado ->
                    vista.progreso.isVisible = estado.ocupado
                    vista.entrar.isEnabled = !estado.ocupado
                    vista.cambiarModo.isEnabled = !estado.ocupado
                    vista.nombre.isVisible = estado.registro
                    vista.confirmacion.isVisible = estado.registro
                    vista.nombre.isEnabled = !estado.ocupado
                    vista.correo.isEnabled = !estado.ocupado
                    vista.password.isEnabled = !estado.ocupado
                    vista.confirmacion.isEnabled = !estado.ocupado
                    vista.entrar.setText(
                        if (estado.registro) R.string.registro else R.string.acceso
                    )
                    vista.cambiarModo.setText(
                        if (estado.registro) R.string.ya_tengo_cuenta else R.string.registro
                    )
                    vista.mensaje.text = estado.error
                    if (estado.registrado) {
                        vista.password.text.clear()
                        vista.confirmacion.text.clear()
                        vista.mensaje.setText(R.string.registro_correcto)
                    }
                    if (estado.dentro) {
                        startActivity(Intent(this@AccesoActivity, PedidosActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }

    private fun enviar() {
        if (modelo.estado.value.registro) {
            modelo.registrar(
                vista.nombre.text.toString(),
                vista.correo.text.toString(),
                vista.password.text.toString(),
                vista.confirmacion.text.toString(),
            )
        } else {
            modelo.entrar(vista.correo.text.toString(), vista.password.text.toString())
        }
    }
}
