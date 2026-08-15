package pe.idat.ventasapp.Cliente.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pe.idat.ventasapp.Modelos.ModeloItemCarrito
import pe.idat.ventasapp.databinding.ItemCarritoBinding
import java.text.NumberFormat
import java.util.Locale

/*Adapter del carrito de compras. Permite sumar, restar o quitar
* un producto del carrito directamente desde la lista.*/
class AdapterCarrito(
    private val context: Context,
    private val listaCarrito: MutableList<ModeloItemCarrito>,
    private val onSumar: (ModeloItemCarrito) -> Unit,
    private val onRestar: (ModeloItemCarrito) -> Unit,
    private val onQuitar: (ModeloItemCarrito) -> Unit
) : RecyclerView.Adapter<AdapterCarrito.ViewHolder>() {

    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    inner class ViewHolder(val binding: ItemCarritoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCarritoBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listaCarrito[position]
        val subtotal = item.precio * item.cantidad

        holder.binding.tvNombre.text = item.nombre
        holder.binding.tvPrecioUnitario.text = "Precio unitario: ${formatoMoneda.format(item.precio)}"
        holder.binding.tvSubtotal.text = "Subtotal: ${formatoMoneda.format(subtotal)}"
        holder.binding.tvCantidad.text = item.cantidad.toString()

        holder.binding.btnMas.setOnClickListener { onSumar(item) }
        holder.binding.btnMenos.setOnClickListener { onRestar(item) }
        holder.binding.btnQuitar.setOnClickListener { onQuitar(item) }
    }

    override fun getItemCount(): Int = listaCarrito.size
}
