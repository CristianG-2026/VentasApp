package pe.idat.ventasapp.Vendedor.Catalogo

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import pe.idat.ventasapp.databinding.ActivityFormProductoBinding

class ActualizarProductoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "extra_producto_id"
    }

    private lateinit var binding: ActivityFormProductoBinding
    private val categoriaRepositorio = CategoriaRepository()
    private val productoRepositorio = ProductoRepository()

    private var categorias: List<Categoria> = emptyList()
    private var productoActual: Producto? = null

    // Las imagenes ya guardadas se muestran como String (URL); las nuevas como Uri local
    private val imagenesEnPantalla = mutableListOf<Any>()
    private lateinit var adapterImagenes: ImagenPreviewAdapter
    private lateinit var selectorImagenes: SelectorImagenes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormProductoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = "Actualizar producto"
        binding.btnGuardarProducto.text = "Actualizar producto"

        configurarImagenes()
        configurarPromocion()

        val productoId = intent.getStringExtra(EXTRA_PRODUCTO_ID)
        if (productoId.isNullOrEmpty()) {
            Toast.makeText(this, "Producto no valido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        cargarDatos(productoId)

        binding.btnGuardarProducto.setOnClickListener { actualizarProducto() }
    }

    private fun configurarImagenes() {
        adapterImagenes = ImagenPreviewAdapter(imagenesEnPantalla) { posicion ->
            imagenesEnPantalla.removeAt(posicion)
            adapterImagenes.actualizarLista(imagenesEnPantalla)
        }
        binding.rvImagenesProducto.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvImagenesProducto.adapter = adapterImagenes

        selectorImagenes = SelectorImagenes(this) { nuevasImagenes ->
            imagenesEnPantalla.addAll(nuevasImagenes)
            adapterImagenes.actualizarLista(imagenesEnPantalla)
        }
        binding.btnAgregarImagen.setOnClickListener { selectorImagenes.mostrarSelector() }
    }

    private fun configurarPromocion() {
        binding.switchPromocion.setOnCheckedChangeListener { _, activo ->
            binding.contenedorPrecioPromocional.visibility = if (activo) View.VISIBLE else View.GONE
        }
    }

    private fun cargarDatos(productoId: String) {
        lifecycleScope.launch {
            try {
                categorias = categoriaRepositorio.listar()
                binding.spinnerCategoria.adapter = ArrayAdapter(
                    this@ActualizarProductoActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    categorias.map { it.nombre }
                )

                val producto = productoRepositorio.obtener(productoId)
                if (producto == null) {
                    Toast.makeText(this@ActualizarProductoActivity, "El producto ya no existe", Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                productoActual = producto
                rellenarFormulario(producto)
            } catch (error: Exception) {
                Toast.makeText(this@ActualizarProductoActivity, "No se pudo cargar: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun rellenarFormulario(producto: Producto) {
        binding.etNombreProducto.setText(producto.nombre)
        binding.etDescripcionProducto.setText(producto.descripcion)
        binding.etPrecioProducto.setText(producto.precio.toString())
        binding.etStockProducto.setText(producto.stock.toString())

        val posicionCategoria = categorias.indexOfFirst { it.id == producto.categoriaId }
        if (posicionCategoria >= 0) binding.spinnerCategoria.setSelection(posicionCategoria)

        binding.switchPromocion.isChecked = producto.enPromocion
        binding.contenedorPrecioPromocional.visibility = if (producto.enPromocion) View.VISIBLE else View.GONE
        if (producto.precioPromocional > 0) {
            binding.etPrecioPromocional.setText(producto.precioPromocional.toString())
        }

        imagenesEnPantalla.clear()
        imagenesEnPantalla.addAll(producto.imagenes)
        adapterImagenes.actualizarLista(imagenesEnPantalla)
    }

    private fun actualizarProducto() {
        val producto = productoActual ?: return
        val nombre = binding.etNombreProducto.text.toString().trim()
        val descripcion = binding.etDescripcionProducto.text.toString().trim()
        val precio = binding.etPrecioProducto.text.toString().toDoubleOrNull()
        val stock = binding.etStockProducto.text.toString().toIntOrNull()
        val posicionCategoria = binding.spinnerCategoria.selectedItemPosition
        val enPromocion = binding.switchPromocion.isChecked
        val precioPromocional = binding.etPrecioPromocional.text.toString().toDoubleOrNull() ?: 0.0

        if (nombre.isEmpty() || precio == null || stock == null) {
            Toast.makeText(this, "Completa nombre, precio y stock correctamente", Toast.LENGTH_SHORT).show()
            return
        }
        if (enPromocion && (precioPromocional <= 0 || precioPromocional >= precio)) {
            Toast.makeText(this, "El precio en promocion debe ser menor al precio normal", Toast.LENGTH_SHORT).show()
            return
        }

        val categoriaElegida = categorias.getOrNull(posicionCategoria)

        // Las imagenes que ya eran URL (String) se conservan; las Uri son nuevas y se suben
        val imagenesConservadas = imagenesEnPantalla.filterIsInstance<String>()
        val imagenesNuevas = imagenesEnPantalla.filterIsInstance<Uri>()

        val productoActualizado = producto.copy(
            nombre = nombre,
            descripcion = descripcion,
            precio = precio,
            stock = stock,
            categoriaId = categoriaElegida?.id ?: producto.categoriaId,
            categoriaNombre = categoriaElegida?.nombre ?: producto.categoriaNombre,
            enPromocion = enPromocion,
            precioPromocional = precioPromocional,
            imagenes = imagenesConservadas
        )

        mostrarCargando(true)
        lifecycleScope.launch {
            try {
                productoRepositorio.actualizar(productoActualizado, imagenesNuevas)
                Toast.makeText(this@ActualizarProductoActivity, "Producto actualizado", Toast.LENGTH_SHORT).show()
                finish()
            } catch (error: Exception) {
                mostrarCargando(false)
                Toast.makeText(this@ActualizarProductoActivity, "No se pudo actualizar: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarCargando(cargando: Boolean) {
        binding.progressProducto.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnGuardarProducto.isEnabled = !cargando
    }
}
