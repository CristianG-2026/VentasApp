package pe.idat.ventasapp.Vendedor.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pe.idat.ventasapp.Modelos.ModeloOrden
import pe.idat.ventasapp.databinding.ItemOrdenBinding
import java.text.NumberFormat
import java.util.Locale

/*Adapter reutilizado tanto por "Mis Órdenes" del cliente como por
* "Órdenes" del vendedor, ya que ambas pantallas listan objetos ModeloOrden.
* mostrarCliente controla si se muestra el nombre del cliente en la tarjeta.*/
class AdapterOrdenes(
    private val context: Context,
    private val listaOrdenes: MutableList<ModeloOrden>,
    private val mostrarCliente: Boolean = false
) : RecyclerView.Adapter<AdapterOrdenes.ViewHolder>() {

    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    inner class ViewHolder(val binding: ItemOrdenBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrdenBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val orden = listaOrdenes[position]

        val idCorto = if (orden.idOrden.length >= 6) orden.idOrden.takeLast(6) else orden.idOrden
        holder.binding.tvIdOrden.text = "Orden #$idCorto"
        holder.binding.tvEstado.text = orden.estado
        holder.binding.tvFecha.text = "Fecha: ${orden.fecha}"
        holder.binding.tvTotal.text = "Total: ${formatoMoneda.format(orden.total)}"

        if (mostrarCliente) {
            holder.binding.tvCliente.visibility = android.view.View.VISIBLE
            holder.binding.tvCliente.text = "Cliente: ${orden.nombreCliente}"
        } else {
            holder.binding.tvCliente.visibility = android.view.View.GONE
        }

        val detalle = orden.productos.values.joinToString(", ") { "${it.cantidad}x ${it.nombre}" }
        holder.binding.tvProductos.text = detalle

        holder.binding.tvProductos.visibility =
            if (detalle.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE
    }

    override fun getItemCount(): Int = listaOrdenes.size
}
