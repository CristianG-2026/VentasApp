package pe.idat.ventasapp.Vendedor.Catalogo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import pe.idat.ventasapp.databinding.ItemCategoriaBinding

class CategoriaAdapter(
    private var categorias: List<Categoria>,
    private val alEliminar: (Categoria) -> Unit
) : RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder>() {

    inner class CategoriaViewHolder(val binding: ItemCategoriaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriaViewHolder {
        val binding = ItemCategoriaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoriaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoriaViewHolder, position: Int) {
        val categoria = categorias[position]
        holder.binding.tvNombreCategoria.text = categoria.nombre
        if (categoria.imagenUrl.isNotEmpty()) {
            Glide.with(holder.binding.imgCategoria).load(categoria.imagenUrl).into(holder.binding.imgCategoria)
        }
        holder.binding.btnEliminarCategoria.setOnClickListener { alEliminar(categoria) }
    }

    override fun getItemCount(): Int = categorias.size

    fun actualizarLista(nuevaLista: List<Categoria>) {
        categorias = nuevaLista
        notifyDataSetChanged()
    }
}
