package pe.idat.ventasapp.Vendedor.Catalogo

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import pe.idat.ventasapp.databinding.ItemProductoVendedorBinding
import java.util.Locale

class ProductoVendedorAdapter(
    private var productos: List<Producto>,
    private val alTocar: (Producto) -> Unit,
    private val alEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoVendedorAdapter.ProductoViewHolder>() {

    inner class ProductoViewHolder(val binding: ItemProductoVendedorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val binding = ItemProductoVendedorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = productos[position]
        val b = holder.binding

        b.tvNombreProducto.text = producto.nombre
        b.tvCategoriaProducto.text = "Categoria: ${producto.categoriaNombre}"

        if (producto.imagenes.isNotEmpty()) {
            Glide.with(b.imgProducto).load(producto.imagenes.first()).into(b.imgProducto)
        }

        if (producto.enPromocion && producto.precioPromocional > 0) {
            b.tvPrecioOriginalProducto.visibility = View.VISIBLE
            b.tvPrecioOriginalProducto.text = String.format(Locale.getDefault(), "S/ %.2f", producto.precio)
            b.tvPrecioOriginalProducto.paintFlags = b.tvPrecioOriginalProducto.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            b.tvPrecioProducto.text = String.format(Locale.getDefault(), "S/ %.2f", producto.precioPromocional)
            b.tvPromocionBadge.visibility = View.VISIBLE
        } else {
            b.tvPrecioOriginalProducto.visibility = View.GONE
            b.tvPrecioProducto.text = String.format(Locale.getDefault(), "S/ %.2f", producto.precio)
            b.tvPromocionBadge.visibility = View.GONE
        }

        b.root.setOnClickListener { alTocar(producto) }
        b.btnEliminarProducto.setOnClickListener { alEliminar(producto) }
    }

    override fun getItemCount(): Int = productos.size

    fun actualizarLista(nuevaLista: List<Producto>) {
        productos = nuevaLista
        notifyDataSetChanged()
    }
}
