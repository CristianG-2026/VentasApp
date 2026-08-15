package pe.idat.ventasapp.Cliente.Nav_Fragments_Cliente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Constantes
import pe.idat.ventasapp.databinding.FragmentMiPerfilCBinding

/*Muestra los datos básicos del cliente con la sesión activa, leídos
* desde "Usuarios/uid" en Firebase.*/
class FragmentMiPerfilC : Fragment() {

    private var _binding: FragmentMiPerfilCBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMiPerfilCBinding.inflate(inflater, container, false)

        val uid = FirebaseAuth.getInstance().uid
        if (uid != null) {
            val ref = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid)
            ref.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (_binding == null) return
                    val nombres = snapshot.child("nombres").getValue(String::class.java) ?: ""
                    val email = snapshot.child("email").getValue(String::class.java) ?: ""
                    val tiempoRegistro = snapshot.child("tiempo_registro").getValue(Long::class.java) ?: 0

                    binding.tvNombrePerfil.text = nombres
                    binding.tvEmailPerfil.text = email
                    if (tiempoRegistro > 0) {
                        binding.tvFechaRegistroPerfil.text =
                            "Cliente desde: ${Constantes().obtenerFecha(tiempoRegistro)}"
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
