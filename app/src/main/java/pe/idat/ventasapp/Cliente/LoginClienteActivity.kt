package pe.idat.ventasapp.Cliente

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import pe.idat.ventasapp.SeleccionActivity
import pe.idat.ventasapp.databinding.ActivityLoginClienteBinding

class LoginClienteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Espere por favor")
        progressDialog.setCanceledOnTouchOutside(false)

        binding.btnLoginC.setOnClickListener {
            validarInfo()
        }

        binding.tvRegistrarC.setOnClickListener {
            startActivity(Intent(applicationContext, RegistroClienteActivity::class.java))
        }

        binding.btnVolverRoles.setOnClickListener {
            volverASeleccionDeRol()
        }
    }

    private var email = ""
    private var password = ""
    private fun validarInfo() {
        email = binding.etEmail.text.toString().trim()
        password = binding.etPassword.text.toString().trim()

        if (email.isEmpty()) {
            binding.etEmail.error = "Ingrese email"
            binding.etEmail.requestFocus()
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Email no válido"
            binding.etEmail.requestFocus()
        } else if (password.isEmpty()) {
            binding.etPassword.error = "Ingrese password"
            binding.etPassword.requestFocus()
        } else {
            loginCliente()
        }
    }

    private fun loginCliente() {
        progressDialog.setMessage("Ingresando")
        progressDialog.show()

        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                validarRolCliente()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "No se pudo iniciar sesión debido a ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun validarRolCliente() {
        val uid = firebaseAuth.uid
        if (uid == null) {
            progressDialog.dismiss()
            Toast.makeText(this, "No se pudo validar la cuenta", Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseDatabase.getInstance().getReference("Usuarios")
            .child(uid).child("tipoUsuario").get()
            .addOnSuccessListener { snapshot ->
                val tipoUsuario = snapshot.value
                    ?.toString()
                    ?.trim()
                    ?.lowercase()
                if (tipoUsuario == "cliente") {
                    progressDialog.dismiss()
                    val intent = Intent(this, MainActivityCliente::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    Toast.makeText(this, "Bienvenido(a)", Toast.LENGTH_SHORT).show()
                } else {
                    firebaseAuth.signOut()
                    progressDialog.dismiss()
                    Toast.makeText(
                        this,
                        "Esta cuenta no es de cliente. Regresa y elige Soy vendedor.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener { error ->
                firebaseAuth.signOut()
                progressDialog.dismiss()
                Toast.makeText(this, "No se pudo validar el rol: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun volverASeleccionDeRol() {
        firebaseAuth.signOut()
        val intent = Intent(this, SeleccionActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}
