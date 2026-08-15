package pe.idat.ventasapp

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Cliente.MainActivityCliente
import pe.idat.ventasapp.Vendedor.MainActivityVendedor

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        firebaseAuth = FirebaseAuth.getInstance()

        verBienvenida()
    }

    private fun verBienvenida() {
        object : CountDownTimer(3000, 1000) {
            override fun onTick(millisUntilFinished: Long) {

            }

            override fun onFinish() {
                comprobarSesion()
            }
        }.start()
    }

    /*Si hay una sesión activa se consulta el tipo de usuario guardado en la
    * base de datos ("vendedor" o "cliente") y se abre su pantalla principal.
    * Si no hay sesión activa, se muestra la pantalla de selección de rol.*/
    private fun comprobarSesion() {
        val usuarioActual = firebaseAuth.currentUser

        if (usuarioActual == null) {
            irASeleccion()
            return
        }

        val ref = try {
            FirebaseDatabase.getInstance()
                .getReference("Usuarios")
                .child(usuarioActual.uid)
        } catch (error: Exception) {
            firebaseAuth.signOut()
            Toast.makeText(this, "No se pudo iniciar Firebase", Toast.LENGTH_LONG).show()
            irASeleccion()
            return
        }

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (isFinishing || isDestroyed) return
                val tipoUsuario = snapshot.child("tipoUsuario")
                    .value
                    ?.toString()
                    ?.trim()
                    ?.lowercase()

                when (tipoUsuario) {
                    "vendedor" -> {
                        abrirPrincipal(MainActivityVendedor::class.java)
                    }
                    "cliente" -> {
                        abrirPrincipal(MainActivityCliente::class.java)
                    }
                    else -> {
                        firebaseAuth.signOut()
                        irASeleccion()
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                firebaseAuth.signOut()
                Toast.makeText(
                    this@SplashScreenActivity,
                    "No se pudo validar la sesión",
                    Toast.LENGTH_SHORT
                ).show()
                irASeleccion()
            }
        })
    }

    private fun abrirPrincipal(destino: Class<*>) {
        if (isFinishing || isDestroyed) return
        val intent = Intent(this, destino).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun irASeleccion() {
        if (isFinishing || isDestroyed) return
        val intent = Intent(this, SeleccionActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}
