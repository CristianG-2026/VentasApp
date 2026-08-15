package pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Cliente.Adapters.AdapterProductosCliente
import pe.idat.ventasapp.Constantes
import pe.idat.ventasapp.Modelos.ModeloItemCarrito
import pe.idat.ventasapp.Modelos.ModeloProducto
import pe.idat.ventasapp.databinding.FragmentTiendaCBinding

/*Muestra todos los productos publicados por cualquier vendedor.
* Permite marcar/desmarcar favoritos y agregar productos al carrito.*/
class FragmentTiendaC : Fragment() {

    private var _binding: FragmentTiendaCBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var refProductos: DatabaseReference
    private lateinit var refFavoritos: DatabaseReference
    private lateinit var listenerProductos: ValueEventListener
    private lateinit var listenerFavoritos: ValueEventListener

    private val listaProductos = mutableListOf<ModeloProducto>()
    private val favoritos = mutableSetOf<String>()
    private lateinit var adapter: AdapterProductosCliente

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTiendaCBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterProductosCliente(
            requireContext(),
            listaProductos,
            favoritos,
            onFavorito = { producto -> alternarFavorito(producto) },
            onAgregarCarrito = { producto -> agregarAlCarrito(producto) }
        )

        binding.rvTienda.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTienda.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        retirarListeners()
        val uid = firebaseAuth.uid
        if (uid == null) {
            _binding?.tvVacio?.visibility = View.VISIBLE
            return
        }

        refProductos = FirebaseDatabase.getInstance().getReference("Productos")
        listenerProductos = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val vista = _binding ?: return
                listaProductos.clear()
                for (item in snapshot.children) {
                    val producto = ModeloProducto.desdeSnapshot(item)
                    if (producto != null) listaProductos.add(producto)
                }
                listaProductos.sortByDescending { it.tiempo }
                adapter.notifyDataSetChanged()
                vista.swipeRefresh.isRefreshing = false
                vista.tvVacio.visibility = if (listaProductos.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                if (_binding == null) return
                binding.swipeRefresh.isRefreshing = false
                context?.let {
                    Toast.makeText(
                        it,
                        "No se pudieron cargar los productos: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        refProductos.addValueEventListener(listenerProductos)

        refFavoritos = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid).child("Favoritos")
        listenerFavoritos = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                favoritos.clear()
                for (item in snapshot.children) {
                    item.key?.let { favoritos.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                if (_binding == null) return
                context?.let {
                    Toast.makeText(
                        it,
                        "No se pudieron cargar los favoritos: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
        refFavoritos.addValueEventListener(listenerFavoritos)
    }

    private fun alternarFavorito(producto: ModeloProducto) {
        if (favoritos.contains(producto.idProducto)) {
            Constantes().eliminarProductoFav(requireContext(), producto.idProducto)
        } else {
            Constantes().agregarProductoFav(requireContext(), producto.idProducto)
        }
    }

    private fun agregarAlCarrito(producto: ModeloProducto) {
        val uid = firebaseAuth.uid ?: return
        val refCarritoItem = FirebaseDatabase.getInstance().getReference("Usuarios")
            .child(uid).child("Carrito").child(producto.idProducto)

        refCarritoItem.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val itemExistente = runCatching {
                    snapshot.getValue(ModeloItemCarrito::class.java)
                }.getOrNull()
                val nuevaCantidad = (itemExistente?.cantidad ?: 0) + 1

                val item = ModeloItemCarrito(
                    idProducto = producto.idProducto,
                    idVendedor = producto.idVendedor,
                    nombre = producto.nombre,
                    precio = producto.precio,
                    cantidad = nuevaCantidad,
                    imagenUrl = producto.imagenUrl
                )

                refCarritoItem.setValue(item)
                    .addOnSuccessListener {
                        context?.let {
                            Toast.makeText(it, "Agregado al carrito", Toast.LENGTH_SHORT).show()
                        }
                    }
            }

            override fun onCancelled(error: DatabaseError) {
                context?.let {
                    Toast.makeText(it, "No se pudo actualizar el carrito", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onStop() {
        retirarListeners()
        super.onStop()
    }

    override fun onDestroyView() {
        retirarListeners()
        binding.rvTienda.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun retirarListeners() {
        if (::refProductos.isInitialized && ::listenerProductos.isInitialized) {
            refProductos.removeEventListener(listenerProductos)
        }
        if (::refFavoritos.isInitialized && ::listenerFavoritos.isInitialized) {
            refFavoritos.removeEventListener(listenerFavoritos)
        }
    }
}
