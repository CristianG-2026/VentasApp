package pe.idat.ventasapp.Cliente

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import pe.idat.ventasapp.Cliente.Nav_Fragments_Cliente.FragmentInicioC
import pe.idat.ventasapp.Cliente.Nav_Fragments_Cliente.FragmentMiPerfilC
import pe.idat.ventasapp.R
import pe.idat.ventasapp.SeleccionActivity
import pe.idat.ventasapp.databinding.ActivityMainClienteBinding

class MainActivityCliente : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        firebaseAuth = FirebaseAuth.getInstance()
        if (!comprobarSesion()) return

        binding.navigationView.setNavigationItemSelectedListener(this)

        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            toolbar,
            R.string.open_drawer,
            R.string.close_drawer
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        if (savedInstanceState == null) {
            replaceFragment(FragmentInicioC())
            binding.navigationView.setCheckedItem(R.id.op_inicio_c)
        }
    }

    private fun cerrarSesion() {
        firebaseAuth.signOut()
        irASeleccionDeRol()
        Toast.makeText(applicationContext, "Has cerrado sesión", Toast.LENGTH_SHORT).show()
    }

    private fun comprobarSesion(): Boolean {
        if (firebaseAuth.currentUser == null) {
            irASeleccionDeRol()
            Toast.makeText(applicationContext, "Cliente no registrado o no autenticado", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun irASeleccionDeRol() {
        val intent = Intent(this, SeleccionActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun replaceFragment(fragment: Fragment) {
        if (isFinishing || supportFragmentManager.isStateSaved) return
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.navFragment, fragment)
            .commit()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.op_inicio_c -> {
                replaceFragment(FragmentInicioC())
            }

            R.id.op_mi_perfil_c -> {
                replaceFragment(FragmentMiPerfilC())
            }

            R.id.op_cerrar_sesion_c -> {
                cerrarSesion()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }
}
