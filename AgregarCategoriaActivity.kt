package pe.idat.ventasapp.Vendedor.Catalogo

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import pe.idat.ventasapp.databinding.ActivityAgregarCategoriaBinding

class AgregarCategoriaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarCategoriaBinding
    private val repositorio = CategoriaRepository()
    private var imagenSeleccionada: Uri? = null

    private lateinit var selectorImagenes: SelectorImagenes

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarCategoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Video 27/28: elegir una imagen de camara o galeria para la categoria
        selectorImagenes = SelectorImagenes(this) { imagenes ->
            val uri = imagenes.firstOrNull() ?: return@SelectorImagenes
            imagenSeleccionada = uri
            Glide.with(this).load(uri).into(binding.imgCategoriaSeleccionada)
        }

        binding.btnElegirImagenCategoria.setOnClickListener {
            selectorImagenes.mostrarSelector()
        }

        binding.btnGuardarCategoria.setOnClickListener {
            guardarCategoria()
        }
    }

    private fun guardarCategoria() {
        val nombre = binding.etNombreCategoria.text.toString().trim()
        if (nombre.isEmpty()) {
            binding.etNombreCategoria.error = "Escribe el nombre de la categoria"
            return
        }

        mostrarCargando(true)
        lifecycleScope.launch {
            try {
                repositorio.agregar(nombre, imagenSeleccionada)
                Toast.makeText(this@AgregarCategoriaActivity, "Categoria guardada", Toast.LENGTH_SHORT).show()
                finish()
            } catch (error: Exception) {
                mostrarCargando(false)
                Toast.makeText(
                    this@AgregarCategoriaActivity,
                    "No se pudo guardar: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarCargando(cargando: Boolean) {
        binding.progressCategoria.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnGuardarCategoria.isEnabled = !cargando
    }
}
