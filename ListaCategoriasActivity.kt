package pe.idat.ventasapp.Vendedor.Catalogo

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import pe.idat.ventasapp.databinding.ActivityListaCategoriasBinding

class ListaCategoriasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaCategoriasBinding
    private val repositorio = CategoriaRepository()
    private val adapter = CategoriaAdapter(emptyList()) { categoria -> confirmarEliminar(categoria) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaCategoriasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvCategorias.layoutManager = LinearLayoutManager(this)
        binding.rvCategorias.adapter = adapter

        binding.fabAgregarCategoria.setOnClickListener {
            startActivity(Intent(this, AgregarCategoriaActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarCategorias()
    }

    private fun cargarCategorias() {
        lifecycleScope.launch {
            try {
                val categorias = repositorio.listar()
                adapter.actualizarLista(categorias)
                binding.tvSinCategorias.visibility = if (categorias.isEmpty()) View.VISIBLE else View.GONE
            } catch (error: Exception) {
                Toast.makeText(this@ListaCategoriasActivity, "No se pudo cargar: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun confirmarEliminar(categoria: Categoria) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar categoria")
            .setMessage("¿Eliminar \"${categoria.nombre}\"? Esta accion no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    repositorio.eliminar(categoria.id)
                    cargarCategorias()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
