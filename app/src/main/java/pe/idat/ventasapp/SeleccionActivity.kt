package pe.idat.ventasapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import pe.idat.ventasapp.Cliente.LoginClienteActivity
import pe.idat.ventasapp.Vendedor.LoginVendedorActivity
import pe.idat.ventasapp.databinding.ActivitySeleccionBinding

/*Pantalla que se muestra cuando no hay ninguna sesión activa.
* El usuario elige si desea ingresar como Vendedor o como Cliente
* y es enviado al login correspondiente.*/
class SeleccionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeleccionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeleccionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSoyVendedor.setOnClickListener {
            startActivity(Intent(this, LoginVendedorActivity::class.java))
            finish()
        }

        binding.btnSoyCliente.setOnClickListener {
            startActivity(Intent(this, LoginClienteActivity::class.java))
            finish()
        }
    }
}
