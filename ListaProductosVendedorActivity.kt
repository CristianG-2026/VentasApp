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
import pe.idat.ventasapp.databinding.ActivityListaProductosVendedorBinding

class ListaProductosVendedorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaProductosVendedorBinding
    private val repositorio = ProductoRepository()

    private val adapter = ProductoVendedorAdapter(
        emptyList(),
        alTocar = { producto -> abrirActualizar(producto) },
        alEliminar = { producto -> confirmarEliminar(producto) }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaProductosVendedorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rvProductosVendedor.layoutManager = LinearLayoutManager(this)
        binding.rvProductosVendedor.adapter = adapter

        binding.fabAgregarProducto.setOnClickListener {
            startActivity(Intent(this, AgregarProductoActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        cargarProductos()
    }

    private fun cargarProductos() {
        lifecycleScope.launch {
            try {
                val productos = repositorio.listarPorVendedor()
                adapter.actualizarLista(productos)
                binding.tvSinProductosVendedor.visibility = if (productos.isEmpty()) View.VISIBLE else View.GONE
            } catch (error: Exception) {
                Toast.makeText(this@ListaProductosVendedorActivity, "No se pudo cargar: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun abrirActualizar(producto: Producto) {
        val intent = Intent(this, ActualizarProductoActivity::class.java)
        intent.putExtra(ActualizarProductoActivity.EXTRA_PRODUCTO_ID, producto.id)
        startActivity(intent)
    }

    private fun confirmarEliminar(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Eliminar \"${producto.nombre}\"? Esta accion no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    repositorio.eliminar(producto.id)
                    cargarProductos()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
