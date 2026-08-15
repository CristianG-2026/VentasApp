package pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente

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
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import pe.idat.ventasapp.Cliente.Adapters.AdapterCarrito
import pe.idat.ventasapp.Constantes
import pe.idat.ventasapp.Modelos.ModeloItemCarrito
import pe.idat.ventasapp.Modelos.ModeloOrden
import pe.idat.ventasapp.databinding.FragmentCarritoCBinding
import java.text.NumberFormat
import java.util.Locale

/*Muestra el carrito de compras del cliente ("Usuarios/uid/Carrito").
* Permite ajustar cantidades y confirmar la compra, lo cual crea
* una nueva Orden y vacía el carrito.*/
class FragmentCarritoC : Fragment() {

    private var _binding: FragmentCarritoCBinding? = null
    private val binding get() = _binding!!

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var refCarrito: DatabaseReference
    private lateinit var listenerCarrito: ValueEventListener

    private val listaCarrito = mutableListOf<ModeloItemCarrito>()
    private lateinit var adapter: AdapterCarrito
    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarritoCBinding.inflate(inflater, container, false)

        firebaseAuth = FirebaseAuth.getInstance()

        adapter = AdapterCarrito(
            requireContext(),
            listaCarrito,
            onSumar = { item -> cambiarCantidad(item, item.cantidad + 1) },
            onRestar = { item ->
                if (item.cantidad > 1) cambiarCantidad(item, item.cantidad - 1)
                else quitarDelCarrito(item)
            },
            onQuitar = { item -> quitarDelCarrito(item) }
        )

        binding.rvCarrito.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCarrito.adapter = adapter

        binding.btnConfirmarCompra.setOnClickListener { confirmarCompra() }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val uid = firebaseAuth.uid ?: return

        refCarrito = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid).child("Carrito")
        listenerCarrito = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_binding == null) return
                listaCarrito.clear()
                for (item in snapshot.children) {
                    val itemCarrito = item.getValue(ModeloItemCarrito::class.java)
                    if (itemCarrito != null) listaCarrito.add(itemCarrito)
                }
                adapter.notifyDataSetChanged()
                actualizarResumen()
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        refCarrito.addValueEventListener(listenerCarrito)
    }

    private fun actualizarResumen() {
        if (_binding == null) return
        val total = listaCarrito.sumOf { it.precio * it.cantidad }
        binding.tvTotalCarrito.text = "Total: ${formatoMoneda.format(total)}"
        binding.tvVacio.visibility = if (listaCarrito.isEmpty()) View.VISIBLE else View.GONE
        binding.layoutResumen.visibility = if (listaCarrito.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun cambiarCantidad(item: ModeloItemCarrito, nuevaCantidad: Long) {
        val uid = firebaseAuth.uid ?: return
        FirebaseDatabase.getInstance().getReference("Usuarios")
            .child(uid).child("Carrito").child(item.idProducto).child("cantidad")
            .setValue(nuevaCantidad)
    }

    private fun quitarDelCarrito(item: ModeloItemCarrito) {
        val uid = firebaseAuth.uid ?: return
        FirebaseDatabase.getInstance().getReference("Usuarios")
            .child(uid).child("Carrito").child(item.idProducto)
            .removeValue()
    }

    private fun confirmarCompra() {
        if (listaCarrito.isEmpty()) return

        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar compra")
            .setMessage("¿Deseas confirmar tu compra por ${binding.tvTotalCarrito.text}?")
            .setPositiveButton("Confirmar") { _, _ -> procesarCompra() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun procesarCompra() {
        val uid = firebaseAuth.uid ?: return

        val refUsuario = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid)
        refUsuario.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nombreCliente = snapshot.child("nombres").getValue(String::class.java) ?: ""

                val refOrdenes = FirebaseDatabase.getInstance().getReference("Ordenes")
                val idOrden = refOrdenes.push().key ?: return

                val tiempo = Constantes().obtenerTiempoD()
                val fecha = Constantes().obtenerFecha(tiempo)
                val total = listaCarrito.sumOf { it.precio * it.cantidad }

                val productosMap = HashMap<String, ModeloItemCarrito>()
                for (item in listaCarrito) {
                    productosMap[item.idProducto] = item
                }

                val orden = ModeloOrden(
                    idOrden = idOrden,
                    idCliente = uid,
                    nombreCliente = nombreCliente,
                    fecha = fecha,
                    tiempo = tiempo,
                    total = total,
                    estado = "Pendiente",
                    productos = productosMap
                )

                refOrdenes.child(idOrden).setValue(orden)
                    .addOnSuccessListener {
                        refUsuario.child("Carrito").removeValue()
                        Toast.makeText(requireContext(), "Compra confirmada", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (::refCarrito.isInitialized && ::listenerCarrito.isInitialized) {
            refCarrito.removeEventListener(listenerCarrito)
        }
        _binding = null
    }
}
