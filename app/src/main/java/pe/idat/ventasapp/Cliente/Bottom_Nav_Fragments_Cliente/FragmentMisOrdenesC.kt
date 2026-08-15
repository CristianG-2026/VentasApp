package pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Modelos.ModeloOrden
import pe.idat.ventasapp.Vendedor.Adapters.AdapterOrdenes
import pe.idat.ventasapp.databinding.FragmentMisOrdenesCBinding

/*Muestra el historial de órdenes de compra del cliente con la sesión activa.*/
class FragmentMisOrdenesC : Fragment() {

    private var _binding: FragmentMisOrdenesCBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var query: Query
    private lateinit var listener: ValueEventListener

    private val listaOrdenes = mutableListOf<ModeloOrden>()
    private lateinit var adapter: AdapterOrdenes

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMisOrdenesCBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterOrdenes(requireContext(), listaOrdenes, mostrarCliente = false)
        binding.rvOrdenes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrdenes.adapter = adapter

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val uid = firebaseAuth.uid ?: return

        query = FirebaseDatabase.getInstance().getReference("Ordenes")
            .orderByChild("idCliente").equalTo(uid)

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                listaOrdenes.clear()
                for (item in snapshot.children) {
                    val orden = item.getValue(ModeloOrden::class.java)
                    if (orden != null) listaOrdenes.add(orden)
                }
                listaOrdenes.sortByDescending { it.tiempo }
                adapter.notifyDataSetChanged()
                binding.tvVacio.visibility = if (listaOrdenes.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        query.addValueEventListener(listener)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::query.isInitialized && ::listener.isInitialized) {
            query.removeEventListener(listener)
        }
        _binding = null
    }
}
