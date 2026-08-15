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
import pe.idat.ventasapp.databinding.FragmentFavoritosCBinding

/*Muestra sólo los productos que el cliente marcó como favoritos.
* Los favoritos se guardan como "Usuarios/uid/Favoritos/idProducto"
* (ver Constantes.agregarProductoFav / eliminarProductoFav).*/
class FragmentFavoritosC : Fragment() {

    private var _binding: FragmentFavoritosCBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var refFavoritos: DatabaseReference
    private lateinit var listenerFavoritos: ValueEventListener

    private val listaProductos = mutableListOf<ModeloProducto>()
    private val favoritos = mutableSetOf<String>()
    private lateinit var adapter: AdapterProductosCliente

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritosCBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterProductosCliente(
            requireContext(),
            listaProductos,
            favoritos,
            onFavorito = { producto ->
                Constantes().eliminarProductoFav(requireContext(), producto.idProducto)
            },
            onAgregarCarrito = { producto -> agregarAlCarrito(producto) }
        )

        binding.rvFavoritos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavoritos.adapter = adapter

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        retirarListener()
        val uid = firebaseAuth.uid ?: return

        refFavoritos = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid).child("Favoritos")
        listenerFavoritos = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return

                favoritos.clear()
                for (item in snapshot.children) {
                    item.key?.let { favoritos.add(it) }
                }

                if (favoritos.isEmpty()) {
                    listaProductos.clear()
                    adapter.notifyDataSetChanged()
                    binding.tvVacio.visibility = View.VISIBLE
                    return
                }

                cargarProductosFavoritos()
            }

            override fun onCancelled(error: DatabaseError) {
                context?.let {
                    Toast.makeText(it, "No se pudieron cargar los favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        }
        refFavoritos.addValueEventListener(listenerFavoritos)
    }

    private fun cargarProductosFavoritos() {
        val refProductos = FirebaseDatabase.getInstance().getReference("Productos")
        refProductos.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                listaProductos.clear()
                for (item in snapshot.children) {
                    val producto = ModeloProducto.desdeSnapshot(item)
                    if (producto != null && favoritos.contains(producto.idProducto)) {
                        listaProductos.add(producto)
                    }
                }
                adapter.notifyDataSetChanged()
                binding.tvVacio.visibility = if (listaProductos.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                context?.let {
                    Toast.makeText(it, "No se pudieron cargar los productos favoritos", Toast.LENGTH_SHORT).show()
                }
            }
        })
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
        retirarListener()
        super.onStop()
    }

    override fun onDestroyView() {
        retirarListener()
        binding.rvFavoritos.adapter = null
        _binding = null
        super.onDestroyView()
    }

    private fun retirarListener() {
        if (::refFavoritos.isInitialized && ::listenerFavoritos.isInitialized) {
            refFavoritos.removeEventListener(listenerFavoritos)
        }
    }
}
