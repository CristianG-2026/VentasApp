package pe.idat.ventasapp.Adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pe.idat.ventasapp.Modelos.ModeloOrden
import pe.idat.ventasapp.databinding.ItemOrdenBinding
import java.util.Locale

/*Adapter reutilizado tanto por "Mis órdenes" del Cliente como por
* "Órdenes" del Vendedor. mostrarCliente=true muestra el nombre del
* cliente que compró (vista del vendedor); en la vista del cliente
* ese texto se oculta porque no aplica.*/
class AdapterOrdenes(
    private val listaOrdenes: MutableList<ModeloOrden>,
    private val mostrarCliente: Boolean
) : RecyclerView.Adapter<AdapterOrdenes.OrdenViewHolder>() {

    inner class OrdenViewHolder(val binding: ItemOrdenBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdenViewHolder {
        val binding = ItemOrdenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrdenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrdenViewHolder, position: Int) {
        val orden = listaOrdenes[position]

        holder.binding.tvIdOrden.text = "Orden #${orden.idOrden.takeLast(6).uppercase(Locale.ROOT)}"
        holder.binding.tvEstado.text = orden.estado
        holder.binding.tvFecha.text = "Fecha: ${orden.fecha}"
        holder.binding.tvTotal.text = "Total: S/. %.2f".format(orden.total)

        if (mostrarCliente) {
            holder.binding.tvCliente.visibility = android.view.View.VISIBLE
            holder.binding.tvCliente.text = "Cliente: ${orden.nombreCliente}"
        } else {
            holder.binding.tvCliente.visibility = android.view.View.GONE
        }

        val textoProductos = orden.productos.values.joinToString(", ") { "${it.cantidad}x ${it.nombre}" }
        holder.binding.tvProductos.text = textoProductos
    }

    override fun getItemCount(): Int = listaOrdenes.size
}
