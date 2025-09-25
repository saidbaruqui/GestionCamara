package com.example.gestioncamara

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import java.io.OutputStream

class FotoActivity : AppCompatActivity() {

    private lateinit var imgFoto: ImageView
    private lateinit var btnFoto: Button
    private lateinit var btnGuardar: Button

    private var fotoBitmap: Bitmap? = null

    // Contrato para tomar la foto
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val extras = result.data?.extras
            val imgBitmap = extras?.get("data") as Bitmap?
            if (imgBitmap != null) {
                imgFoto.setImageBitmap(imgBitmap)
                fotoBitmap = imgBitmap
            }
        }
    }

    // Contrato para solicitar permisos
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            guardarImagen()
        } else {
            Toast.makeText(this, "Permiso de almacenamiento denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_foto)

        val toolbar: Toolbar = findViewById(R.id.toolbar_foto)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Tomar Fotografía"
        toolbar.setNavigationOnClickListener {
            finish()
        }

        imgFoto = findViewById(R.id.imgFoto)
        btnFoto = findViewById(R.id.btnFoto)
        btnGuardar = findViewById(R.id.btnGuardar)

        btnFoto.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        }

        btnGuardar.setOnClickListener {
            if (fotoBitmap != null) {
                verificarYGuardarImagen()
            } else {
                Toast.makeText(this, "Primero toma una foto para guardar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verificarYGuardarImagen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // No se necesita permiso explícito para guardar en la galería en Android 10+
            guardarImagen()
        } else {
            // Para versiones anteriores se necesita WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                guardarImagen()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    private fun guardarImagen() {
        val resolver = contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "Imagen_${System.currentTimeMillis()}.jpg")
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/Camera")
        }

        var uri: Uri? = null
        try {
            uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                val outputStream: OutputStream? = resolver.openOutputStream(uri)
                if (outputStream != null) {
                    fotoBitmap?.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                    outputStream.close()
                    Toast.makeText(this, "Imagen guardada en la galería", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Error al guardar la imagen", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Error al crear la URI de la imagen", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
