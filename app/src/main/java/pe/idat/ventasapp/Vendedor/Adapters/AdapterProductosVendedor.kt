package pe.idat.ventasapp.Vendedor.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pe.idat.ventasapp.ImagenProductoUtils
import pe.idat.ventasapp.Modelos.ModeloProducto
import pe.idat.ventasapp.R
import pe.idat.ventasapp.databinding.ItemProductoVendedorBinding
import java.text.NumberFormat
import java.util.Locale

/*Adapter que muestra la lista de productos publicados por el vendedor
* que tiene la sesión activa, con opciones para editar o eliminar cada uno.*/
class AdapterProductosVendedor(
    private val context: Context,
    private val listaProductos: MutableList<ModeloProducto>,
    private val onEditar: (ModeloProducto) -> Unit,
    private val onEliminar: (ModeloProducto) -> Unit
) : RecyclerView.Adapter<AdapterProductosVendedor.ViewHolder>() {

    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    inner class ViewHolder(val binding: ItemProductoVendedorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductoVendedorBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.binding.tvNombre.text = producto.nombre
        holder.binding.tvPrecio.text = formatoMoneda.format(producto.precio)
        holder.binding.tvStock.text = "Stock: ${producto.stock}"

        ImagenProductoUtils.cargar(
            holder.binding.ivProducto,
            producto.imagenUrl,
            producto.imagenBase64,
            R.drawable.icono_mis_productos
        )

        holder.binding.btnEditar.setOnClickListener { onEditar(producto) }
        holder.binding.btnEliminar.setOnClickListener { onEliminar(producto) }
    }

    override fun getItemCount(): Int = listaProductos.size
}
