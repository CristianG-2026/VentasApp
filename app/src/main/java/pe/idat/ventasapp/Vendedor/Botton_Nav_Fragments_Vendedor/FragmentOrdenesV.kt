package pe.idat.ventasapp.Vendedor.Botton_Nav_Fragments_Vendedor

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Modelos.ModeloOrden
import pe.idat.ventasapp.Vendedor.Adapters.AdapterOrdenes
import pe.idat.ventasapp.databinding.FragmentOrdenesVBinding

/*Muestra las órdenes que contienen al menos un producto publicado por el
* vendedor con la sesión activa. Como Firebase Realtime Database no permite
* consultar dentro de mapas anidados, se revisan todas las órdenes y se
* filtran del lado del cliente comparando "idVendedor" de cada producto.*/
class FragmentOrdenesV : Fragment() {

    private var _binding: FragmentOrdenesVBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var refOrdenes: DatabaseReference
    private lateinit var listener: ValueEventListener

    private val listaOrdenes = mutableListOf<ModeloOrden>()
    private lateinit var adapter: AdapterOrdenes

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdenesVBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterOrdenes(requireContext(), listaOrdenes, mostrarCliente = true)
        binding.rvOrdenesV.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrdenesV.adapter = adapter

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val uid = firebaseAuth.uid ?: return

        refOrdenes = FirebaseDatabase.getInstance().getReference("Ordenes")
        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                listaOrdenes.clear()
                for (item in snapshot.children) {
                    val orden = item.getValue(ModeloOrden::class.java) ?: continue
                    val tieneMiProducto = orden.productos.values.any { it.idVendedor == uid }
                    if (tieneMiProducto) listaOrdenes.add(orden)
                }
                listaOrdenes.sortByDescending { it.tiempo }
                adapter.notifyDataSetChanged()
                binding.tvVacio.visibility = if (listaOrdenes.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        refOrdenes.addValueEventListener(listener)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::refOrdenes.isInitialized && ::listener.isInitialized) {
            refOrdenes.removeEventListener(listener)
        }
        _binding = null
    }
}
