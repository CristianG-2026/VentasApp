package pe.idat.ventasapp.Cliente.Adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import pe.idat.ventasapp.ImagenProductoUtils
import pe.idat.ventasapp.Modelos.ModeloProducto
import pe.idat.ventasapp.R
import pe.idat.ventasapp.databinding.ItemProductoClienteBinding
import java.text.NumberFormat
import java.util.Locale

/*Adapter que muestra productos de todos los vendedores (tienda) o
* solamente los favoritos del cliente, según la lista que reciba.*/
class AdapterProductosCliente(
    private val context: Context,
    private val listaProductos: MutableList<ModeloProducto>,
    private val favoritos: MutableSet<String>,
    private val onFavorito: (ModeloProducto) -> Unit,
    private val onAgregarCarrito: (ModeloProducto) -> Unit
) : RecyclerView.Adapter<AdapterProductosCliente.ViewHolder>() {

    private val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "PE"))

    inner class ViewHolder(val binding: ItemProductoClienteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductoClienteBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.binding.tvNombre.text = producto.nombre
        holder.binding.tvPrecio.text = formatoMoneda.format(producto.precio)
        holder.binding.tvVendedor.text = "Vendido por: ${producto.nombreVendedor}"
        holder.binding.tvDescripcion.text = producto.descripcion
        holder.binding.tvStock.text = "Stock disponible: ${producto.stock}"

        ImagenProductoUtils.cargar(
            holder.binding.ivProducto,
            producto.imagenUrl,
            producto.imagenBase64,
            R.drawable.icono_mi_tienda
        )

        val esFavorito = favoritos.contains(producto.idProducto)
        holder.binding.btnFavorito.alpha = if (esFavorito) 1f else 0.35f

        holder.binding.btnFavorito.setOnClickListener { onFavorito(producto) }
        holder.binding.btnAgregarCarrito.setOnClickListener { onAgregarCarrito(producto) }
    }

    override fun getItemCount(): Int = listaProductos.size
}
