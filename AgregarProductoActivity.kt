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

class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormProductoBinding
    private val categoriaRepositorio = CategoriaRepository()
    private val productoRepositorio = ProductoRepository()

    private var categorias: List<Categoria> = emptyList()
    private val imagenesElegidas = mutableListOf<Any>() // Uri locales, aun sin subir
    private lateinit var adapterImagenes: ImagenPreviewAdapter
    private lateinit var selectorImagenes: SelectorImagenes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormProductoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.toolbar.title = "Agregar producto"
        binding.btnGuardarProducto.text = "Guardar producto"

        configurarImagenes()
        configurarPromocion()
        cargarCategorias()

        binding.btnGuardarProducto.setOnClickListener { guardarProducto() }
    }

    private fun configurarImagenes() {
        adapterImagenes = ImagenPreviewAdapter(imagenesElegidas) { posicion ->
            imagenesElegidas.removeAt(posicion)
            adapterImagenes.actualizarLista(imagenesElegidas)
        }
        binding.rvImagenesProducto.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvImagenesProducto.adapter = adapterImagenes

        // Video 28: permite elegir varias imagenes, no solo una
        selectorImagenes = SelectorImagenes(this) { nuevasImagenes ->
            imagenesElegidas.addAll(nuevasImagenes)
            adapterImagenes.actualizarLista(imagenesElegidas)
        }
        binding.btnAgregarImagen.setOnClickListener { selectorImagenes.mostrarSelector() }
    }

    private fun configurarPromocion() {
        binding.switchPromocion.setOnCheckedChangeListener { _, activo ->
            binding.contenedorPrecioPromocional.visibility = if (activo) View.VISIBLE else View.GONE
        }
    }

    private fun cargarCategorias() {
        lifecycleScope.launch {
            try {
                categorias = categoriaRepositorio.listar()
                val nombres = categorias.map { it.nombre }
                if (nombres.isEmpty()) {
                    Toast.makeText(
                        this@AgregarProductoActivity,
                        "Primero crea al menos una categoria",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }
                binding.spinnerCategoria.adapter = ArrayAdapter(
                    this@AgregarProductoActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    nombres
                )
            } catch (error: Exception) {
                Toast.makeText(this@AgregarProductoActivity, "No se pudieron cargar categorias: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun guardarProducto() {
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
        if (categorias.isEmpty() || posicionCategoria < 0) {
            Toast.makeText(this, "Elige una categoria", Toast.LENGTH_SHORT).show()
            return
        }
        if (enPromocion && (precioPromocional <= 0 || precioPromocional >= precio)) {
            Toast.makeText(this, "El precio en promocion debe ser menor al precio normal", Toast.LENGTH_SHORT).show()
            return
        }

        val categoriaElegida = categorias[posicionCategoria]
        val uris = imagenesElegidas.filterIsInstance<Uri>()

        val producto = Producto(
            nombre = nombre,
            descripcion = descripcion,
            precio = precio,
            stock = stock,
            categoriaId = categoriaElegida.id,
            categoriaNombre = categoriaElegida.nombre,
            enPromocion = enPromocion,
            precioPromocional = precioPromocional
        )

        mostrarCargando(true)
        lifecycleScope.launch {
            try {
                productoRepositorio.agregar(producto, uris)
                Toast.makeText(this@AgregarProductoActivity, "Producto guardado", Toast.LENGTH_SHORT).show()
                finish()
            } catch (error: Exception) {
                mostrarCargando(false)
                Toast.makeText(this@AgregarProductoActivity, "No se pudo guardar: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun mostrarCargando(cargando: Boolean) {
        binding.progressProducto.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnGuardarProducto.isEnabled = !cargando
    }
}
