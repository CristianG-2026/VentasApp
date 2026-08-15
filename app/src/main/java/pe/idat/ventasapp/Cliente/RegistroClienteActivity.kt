package pe.idat.ventasapp.Cliente

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import pe.idat.ventasapp.Constantes
import pe.idat.ventasapp.databinding.ActivityRegistroClienteBinding

class RegistroClienteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog

    private var nombres = ""
    private var email = ""
    private var password = ""
    private var cpassword = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Espere por favor")
        progressDialog.setCanceledOnTouchOutside(false)

        binding.btnRegistrarC.setOnClickListener {
            validarInformacion()
        }
    }

    private fun validarInformacion() {
        nombres = binding.etNombresC.text.toString().trim()
        email = binding.etEmailC.text.toString().trim()
        password = binding.etPasswordC.text.toString().trim()
        cpassword = binding.etCPasswordC.text.toString().trim()

        if (nombres.isEmpty()) {
            binding.etNombresC.error = "Ingrese sus nombres"
            binding.etNombresC.requestFocus()
        } else if (email.isEmpty()) {
            binding.etEmailC.error = "Ingrese email"
            binding.etEmailC.requestFocus()
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmailC.error = "Email no válido"
            binding.etEmailC.requestFocus()
        } else if (password.isEmpty()) {
            binding.etPasswordC.error = "Ingrese password"
            binding.etPasswordC.requestFocus()
        } else if (password.length <= 6) {
            binding.etPasswordC.error = "Necesita 6 o más car."
            binding.etPasswordC.requestFocus()
        } else if (cpassword.isEmpty()) {
            binding.etCPasswordC.error = "Confirme password"
            binding.etCPasswordC.requestFocus()
        } else if (password != cpassword) {
            binding.etCPasswordC.error = "No coincide"
            binding.etCPasswordC.requestFocus()
        } else {
            registrarCliente()
        }
    }

    private fun registrarCliente() {
        progressDialog.setMessage("Creando cuenta")
        progressDialog.show()

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                insertarInfoBD()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Falló el registro debido a ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun insertarInfoBD() {
        progressDialog.setMessage("Guardando información...")

        val uidBD = firebaseAuth.uid ?: return // Evita crash si el UID llega nulo
        val tiempoBD = Constantes().obtenerTiempoD()

        val datosCliente = HashMap<String, Any>()
        datosCliente["uid"] = uidBD
        datosCliente["nombres"] = nombres
        datosCliente["email"] = email
        datosCliente["tipoUsuario"] = "cliente"
        datosCliente["tiempo_registro"] = tiempoBD

        val references = FirebaseDatabase.getInstance().getReference("Usuarios")
        references.child(uidBD)
            .setValue(datosCliente)
            .addOnSuccessListener {
                progressDialog.dismiss()
                startActivity(Intent(this, MainActivityCliente::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Falló el registro en BD debido a ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
