package pe.idat.ventasapp.Vendedor

import android.app.ProgressDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Constantes
import pe.idat.ventasapp.ImagenProductoUtils
import pe.idat.ventasapp.Modelos.ModeloProducto
import pe.idat.ventasapp.R
import pe.idat.ventasapp.databinding.ActivityAgregarProductoBinding
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.roundToInt

/*
 * Permite crear o editar un producto. La imagen puede llegar desde una URL,
 * la galería o la cámara. Las imágenes locales se comprimen antes de guardarse
 * en Firebase Realtime Database para que también puedan verlas los clientes.
 */
class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarProductoBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog

    private var idProducto: String? = null
    private var modoEditar = false
    private var imagenSeleccionadaUri: Uri? = null
    private var fotoTemporalUri: Uri? = null
    private var imagenBase64Actual = ""
    private var tiempoProducto = 0L

    private var nombre = ""
    private var descripcion = ""
    private var precioTxt = ""
    private var stockTxt = ""
    private var imagenUrl = ""

    private val elegirImagenLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { usarImagenLocal(it) }
        }

    private val tomarFotoLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
            if (tomada) {
                fotoTemporalUri?.let { usarImagenLocal(it) }
            } else {
                Toast.makeText(this, "No se tomó ninguna foto", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarProductoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        firebaseAuth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this).apply {
            setCanceledOnTouchOutside(false)
        }

        idProducto = intent.getStringExtra("idProducto")
        modoEditar = idProducto != null

        if (modoEditar) {
            supportActionBar?.title = getString(R.string.txt_editar_producto)
            binding.btnEliminarProducto.visibility = View.VISIBLE
            cargarDatosProducto()
        } else {
            supportActionBar?.title = getString(R.string.txt_agregar_producto)
        }

        binding.btnElegirGaleria.setOnClickListener {
            elegirImagenLauncher.launch("image/*")
        }

        binding.btnTomarFoto.setOnClickListener {
            abrirCamara()
        }

        binding.etImagenProducto.doAfterTextChanged { texto ->
            if (!binding.etImagenProducto.hasFocus()) return@doAfterTextChanged

            imagenSeleccionadaUri = null
            imagenBase64Actual = ""
            val url = texto?.toString()?.trim().orEmpty()

            if (url.startsWith("https://")) {
                Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.icono_mis_productos)
                    .error(R.drawable.icono_mis_productos)
                    .into(binding.ivPreview)
            } else if (url.isEmpty()) {
                binding.ivPreview.setImageResource(R.drawable.icono_mis_productos)
            }
        }

        binding.btnGuardarProducto.setOnClickListener {
            validarInfo()
        }

        binding.btnEliminarProducto.setOnClickListener {
            eliminarProducto()
        }
    }

    private fun abrirCamara() {
        try {
            val directorio = File(cacheDir, "imagenes_productos").apply { mkdirs() }
            val archivo = File.createTempFile("producto_", ".jpg", directorio)
            val uriFoto = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                archivo
            )
            fotoTemporalUri = uriFoto
            tomarFotoLauncher.launch(uriFoto)
        } catch (error: Exception) {
            Toast.makeText(this, "No se pudo abrir la cámara: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun usarImagenLocal(uri: Uri) {
        imagenSeleccionadaUri = uri
        imagenBase64Actual = ""
        binding.etImagenProducto.clearFocus()
        binding.etImagenProducto.setText("")

        Glide.with(this)
            .load(uri)
            .placeholder(R.drawable.icono_mis_productos)
            .error(R.drawable.icono_mis_productos)
            .into(binding.ivPreview)
    }

    private fun cargarDatosProducto() {
        val productoId = idProducto ?: return
        FirebaseDatabase.getInstance().getReference("Productos").child(productoId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val producto = ModeloProducto.desdeSnapshot(snapshot) ?: return
                    binding.etNombreProducto.setText(producto.nombre)
                    binding.etDescripcionProducto.setText(producto.descripcion)
                    binding.etPrecioProducto.setText(producto.precio.toString())
                    binding.etStockProducto.setText(producto.stock.toString())
                    binding.etImagenProducto.setText(producto.imagenUrl)

                    imagenBase64Actual = producto.imagenBase64
                    tiempoProducto = producto.tiempo

                    ImagenProductoUtils.cargar(
                        binding.ivPreview,
                        producto.imagenUrl,
                        producto.imagenBase64,
                        R.drawable.icono_mis_productos
                    )
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@AgregarProductoActivity,
                        "No se pudo cargar el producto: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun validarInfo() {
        nombre = binding.etNombreProducto.text.toString().trim()
        descripcion = binding.etDescripcionProducto.text.toString().trim()
        precioTxt = binding.etPrecioProducto.text.toString().trim()
        stockTxt = binding.etStockProducto.text.toString().trim()
        imagenUrl = binding.etImagenProducto.text.toString().trim()

        when {
            nombre.isEmpty() -> {
                binding.etNombreProducto.error = "Ingrese el nombre del producto"
                binding.etNombreProducto.requestFocus()
            }

            descripcion.isEmpty() -> {
                binding.etDescripcionProducto.error = "Ingrese una descripción"
                binding.etDescripcionProducto.requestFocus()
            }

            precioTxt.isEmpty() -> {
                binding.etPrecioProducto.error = "Ingrese el precio"
                binding.etPrecioProducto.requestFocus()
            }

            stockTxt.isEmpty() -> {
                binding.etStockProducto.error = "Ingrese el stock"
                binding.etStockProducto.requestFocus()
            }

            imagenSeleccionadaUri == null &&
                imagenUrl.isNotEmpty() &&
                (!imagenUrl.startsWith("https://") ||
                    !Patterns.WEB_URL.matcher(imagenUrl).matches()) -> {
                binding.etImagenProducto.error = "Ingrese una URL válida que comience con https://"
                binding.etImagenProducto.requestFocus()
            }

            else -> guardarProducto()
        }
    }

    private fun guardarProducto() {
        val uid = firebaseAuth.uid
        if (uid == null) {
            Toast.makeText(this, "La sesión terminó. Vuelve a iniciar sesión.", Toast.LENGTH_LONG).show()
            return
        }

        val precio = precioTxt.replace(",", ".").toDoubleOrNull()
        val stock = stockTxt.toLongOrNull()

        if (precio == null || precio < 0) {
            binding.etPrecioProducto.error = "Precio no válido"
            binding.etPrecioProducto.requestFocus()
            return
        }

        if (stock == null || stock < 0) {
            binding.etStockProducto.error = "Stock no válido"
            binding.etStockProducto.requestFocus()
            return
        }

        progressDialog.setMessage("Guardando producto...")
        progressDialog.show()

        val refUsuario = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid)
        refUsuario.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nombreVendedor =
                    snapshot.child("nombres").getValue(String::class.java).orEmpty()
                val refProductos = FirebaseDatabase.getInstance().getReference("Productos")
                val idFinal = idProducto ?: refProductos.push().key.orEmpty()

                if (idFinal.isEmpty()) {
                    progressDialog.dismiss()
                    Toast.makeText(
                        this@AgregarProductoActivity,
                        "No se pudo generar el producto",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val uriLocal = imagenSeleccionadaUri
                if (uriLocal != null) {
                    procesarImagenLocal(
                        uriLocal,
                        refProductos,
                        idFinal,
                        uid,
                        nombreVendedor,
                        precio,
                        stock
                    )
                } else {
                    val base64Final = if (imagenUrl.isNotEmpty()) "" else imagenBase64Actual
                    guardarDatosProducto(
                        refProductos,
                        idFinal,
                        uid,
                        nombreVendedor,
                        precio,
                        stock,
                        imagenUrl,
                        base64Final
                    )
                }
            }

            override fun onCancelled(error: DatabaseError) {
                progressDialog.dismiss()
                Toast.makeText(
                    this@AgregarProductoActivity,
                    "Error de Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun procesarImagenLocal(
        uri: Uri,
        refProductos: DatabaseReference,
        idFinal: String,
        uid: String,
        nombreVendedor: String,
        precio: Double,
        stock: Long
    ) {
        progressDialog.setMessage("Procesando imagen...")

        Thread {
            val imagenCodificada = codificarImagen(uri)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread

                if (imagenCodificada == null) {
                    progressDialog.dismiss()
                    Toast.makeText(
                        this,
                        "No se pudo procesar la imagen. Elige otra foto o usa una URL.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@runOnUiThread
                }

                progressDialog.setMessage("Guardando producto...")
                guardarDatosProducto(
                    refProductos,
                    idFinal,
                    uid,
                    nombreVendedor,
                    precio,
                    stock,
                    "",
                    imagenCodificada
                )
            }
        }.start()
    }

    private fun guardarDatosProducto(
        refProductos: DatabaseReference,
        idFinal: String,
        uid: String,
        nombreVendedor: String,
        precio: Double,
        stock: Long,
        urlFinal: String,
        base64Final: String
    ) {
        val datosProducto = hashMapOf<String, Any>(
            "idProducto" to idFinal,
            "idVendedor" to uid,
            "nombreVendedor" to nombreVendedor,
            "nombre" to nombre,
            "descripcion" to descripcion,
            "precio" to precio,
            "stock" to stock,
            "imagenUrl" to urlFinal,
            "imagenBase64" to base64Final,
            "tiempo" to if (tiempoProducto > 0L) {
                tiempoProducto
            } else {
                Constantes().obtenerTiempoD()
            }
        )

        refProductos.child(idFinal)
            .setValue(datosProducto)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Producto guardado", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun codificarImagen(uri: Uri): String? {
        return try {
            val bitmapOriginal = decodificarBitmap(uri) ?: return null
            var bitmapFinal = redimensionar(bitmapOriginal, 640)
            val salida = ByteArrayOutputStream()
            bitmapFinal.compress(Bitmap.CompressFormat.JPEG, 58, salida)

            if (salida.size() > 350_000) {
                salida.reset()
                bitmapFinal = redimensionar(bitmapFinal, 480)
                bitmapFinal.compress(Bitmap.CompressFormat.JPEG, 45, salida)
            }

            if (salida.size() > 450_000) {
                null
            } else {
                Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun decodificarBitmap(uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val ladoMayor = maxOf(info.size.width, info.size.height)
                if (ladoMayor > 1200) {
                    val escala = 1200f / ladoMayor
                    decoder.setTargetSize(
                        (info.size.width * escala).roundToInt(),
                        (info.size.height * escala).roundToInt()
                    )
                }
            }
        } else {
            decodificarBitmapLegacy(uri)
        }
    }

    private fun decodificarBitmapLegacy(uri: Uri): Bitmap? {
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { entrada ->
            BitmapFactory.decodeStream(entrada, null, opciones)
        }

        if (opciones.outWidth <= 0 || opciones.outHeight <= 0) return null

        var muestra = 1
        while (opciones.outWidth / muestra > 1200 || opciones.outHeight / muestra > 1200) {
            muestra *= 2
        }

        opciones.inJustDecodeBounds = false
        opciones.inSampleSize = muestra
        return contentResolver.openInputStream(uri)?.use { entrada ->
            BitmapFactory.decodeStream(entrada, null, opciones)
        }
    }

    private fun redimensionar(bitmap: Bitmap, limite: Int): Bitmap {
        val ladoMayor = maxOf(bitmap.width, bitmap.height)
        if (ladoMayor <= limite) return bitmap

        val escala = limite.toFloat() / ladoMayor
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * escala).roundToInt(),
            (bitmap.height * escala).roundToInt(),
            true
        )
    }

    private fun eliminarProducto() {
        val id = idProducto ?: return
        progressDialog.setMessage("Eliminando producto...")
        progressDialog.show()

        FirebaseDatabase.getInstance().getReference("Productos").child(id)
            .removeValue()
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }
}
