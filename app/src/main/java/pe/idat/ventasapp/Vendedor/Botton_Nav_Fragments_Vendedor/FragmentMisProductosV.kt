package pe.idat.ventasapp.Vendedor.Botton_Nav_Fragments_Vendedor

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Modelos.ModeloProducto
import pe.idat.ventasapp.Vendedor.AgregarProductoActivity
import pe.idat.ventasapp.Vendedor.Adapters.AdapterProductosVendedor
import pe.idat.ventasapp.databinding.FragmentMisProductosVBinding

/*Muestra únicamente los productos publicados por el vendedor con la
* sesión activa, leyendo el nodo "Productos" filtrado por "idVendedor".*/
class FragmentMisProductosV : Fragment() {

    private var _binding: FragmentMisProductosVBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var query: Query
    private lateinit var listener: ValueEventListener

    private val listaProductos = mutableListOf<ModeloProducto>()
    private lateinit var adapter: AdapterProductosVendedor

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMisProductosVBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterProductosVendedor(
            requireContext(),
            listaProductos,
            onEditar = { producto ->
                val intent = Intent(requireContext(), AgregarProductoActivity::class.java)
                intent.putExtra("idProducto", producto.idProducto)
                startActivity(intent)
            },
            onEliminar = { producto -> confirmarEliminar(producto) }
        )

        binding.rvProductos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProductos.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            cargarProductos()
        }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        cargarProductos()
    }

    private fun cargarProductos() {
        val uid = firebaseAuth.uid ?: return

        if (::query.isInitialized && ::listener.isInitialized) {
            query.removeEventListener(listener)
        }

        query = FirebaseDatabase.getInstance().getReference("Productos")
            .orderByChild("idVendedor").equalTo(uid)

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                listaProductos.clear()
                for (item in snapshot.children) {
                    val producto = ModeloProducto.desdeSnapshot(item)
                    if (producto != null) listaProductos.add(producto)
                }
                listaProductos.sortByDescending { it.tiempo }
                adapter.notifyDataSetChanged()

                binding.tvVacio.visibility = if (listaProductos.isEmpty()) View.VISIBLE else View.GONE
                binding.swipeRefresh.isRefreshing = false
            }

            override fun onCancelled(error: DatabaseError) {
                if (_binding == null) return
                binding.swipeRefresh.isRefreshing = false
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }

        query.addValueEventListener(listener)
    }

    private fun confirmarEliminar(producto: ModeloProducto) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar producto")
            .setMessage("¿Deseas eliminar \"${producto.nombre}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                FirebaseDatabase.getInstance().getReference("Productos")
                    .child(producto.idProducto)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Producto eliminado", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::query.isInitialized && ::listener.isInitialized) {
            query.removeEventListener(listener)
        }
        _binding = null
    }
}
