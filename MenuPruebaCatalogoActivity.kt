package pe.idat.ventasapp.Vendedor.Catalogo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import pe.idat.ventasapp.databinding.ActivityMenuPruebaCatalogoBinding

// Pantalla de prueba para correr este modulo de forma independiente
class MenuPruebaCatalogoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuPruebaCatalogoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuPruebaCatalogoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAgregarCategoria.setOnClickListener {
            startActivity(Intent(this, AgregarCategoriaActivity::class.java))
        }
        binding.btnListaCategorias.setOnClickListener {
            startActivity(Intent(this, ListaCategoriasActivity::class.java))
        }
        binding.btnAgregarProducto.setOnClickListener {
            startActivity(Intent(this, AgregarProductoActivity::class.java))
        }
        binding.btnMisProductos.setOnClickListener {
            startActivity(Intent(this, ListaProductosVendedorActivity::class.java))
        }
    }
}
