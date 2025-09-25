package com.example.gestioncamara

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LectorActivity : AppCompatActivity() {

    // Instancias de los componentes de la UI
    private lateinit var edtCodigo: EditText
    private lateinit var edtDescripcion: EditText
    private lateinit var edtProveedor: EditText
    private lateinit var edtUbicacion: EditText
    private lateinit var btnEscanear: Button
    private lateinit var btnCapturar: Button
    private lateinit var btnLimpiar: Button
    private lateinit var btnBuscar: Button

    // Clase para representar un registro de código
    data class Registro(
        val codigo: String,
        val descripcion: String,
        val proveedor: String,
        val ubicacion: String
    )

    // Arreglo para almacenar registros
    private val registros = mutableListOf<Registro>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lector)

        // Configurar la toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbar_lector)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Lector de Barra y QR"
        toolbar.setNavigationOnClickListener {
            finish()
        }

        // Asociar componentes gráficos
        edtCodigo = findViewById(R.id.edtCodigo)
        edtDescripcion = findViewById(R.id.edtDescripcion)
        edtProveedor = findViewById(R.id.edtProveedor)
        edtUbicacion = findViewById(R.id.edtUbicacion)
        btnEscanear = findViewById(R.id.btnEscanear)
        btnCapturar = findViewById(R.id.btnCapturar)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        btnBuscar = findViewById(R.id.btnBuscar)

        // Eventos de los botones
        btnEscanear.setOnClickListener { escanearCodigo() }
        btnCapturar.setOnClickListener { capturar() }
        btnLimpiar.setOnClickListener { limpiar() }
        btnBuscar.setOnClickListener { buscar() }
    }

    private fun escanearCodigo() {
        val intentIntegrator = IntentIntegrator(this)
        intentIntegrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
        intentIntegrator.setPrompt("Lector de códigos")
        intentIntegrator.setCameraId(0) // Usar cámara trasera
        intentIntegrator.setBeepEnabled(true)
        intentIntegrator.setBarcodeImageEnabled(true)
        intentIntegrator.initiateScan()
    }

    // Método para manejar el resultado del escaneo
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val intentResult: IntentResult? = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (intentResult != null) {
            if (intentResult.contents == null) {
                Toast.makeText(this, "Lectura cancelada", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Código leído", Toast.LENGTH_SHORT).show()
                edtCodigo.setText(intentResult.contents)
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun capturar() {
        if (edtCodigo.text.toString().isNotEmpty() &&
            edtDescripcion.text.toString().isNotEmpty() &&
            edtProveedor.text.toString().isNotEmpty() &&
            edtUbicacion.text.toString().isNotEmpty()) {

            val nuevoRegistro = Registro(
                codigo = edtCodigo.text.toString(),
                descripcion = edtDescripcion.text.toString(),
                proveedor = edtProveedor.text.toString(),
                ubicacion = edtUbicacion.text.toString()
            )

            // Añadir el nuevo registro al arreglo
            registros.add(nuevoRegistro)
            Toast.makeText(this, "Registro capturado y guardado", Toast.LENGTH_SHORT).show()

            limpiar()
        } else {
            Toast.makeText(this, "Debe registrar todos los datos", Toast.LENGTH_LONG).show()
        }
    }

    private fun buscar() {
        val codigoBuscado = edtCodigo.text.toString()
        if (codigoBuscado.isNotEmpty()) {
            val registroEncontrado = registros.find { it.codigo == codigoBuscado }
            if (registroEncontrado != null) {
                edtDescripcion.setText(registroEncontrado.descripcion)
                edtProveedor.setText(registroEncontrado.proveedor)
                edtUbicacion.setText(registroEncontrado.ubicacion)
                Toast.makeText(this, "Registro encontrado", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Registro no encontrado", Toast.LENGTH_LONG).show()
                limpiar()
                edtCodigo.setText(codigoBuscado) // Mantener el código buscado
            }
        } else {
            Toast.makeText(this, "Debe ingresar un código para buscar", Toast.LENGTH_LONG).show()
        }
    }

    private fun limpiar() {
        edtCodigo.setText("")
        edtDescripcion.setText("")
        edtProveedor.setText("")
        edtUbicacion.setText("")
        edtCodigo.requestFocus()
    }
}
