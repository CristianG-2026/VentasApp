package pe.idat.ventasapp.Vendedor.Catalogo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import pe.idat.ventasapp.databinding.ItemImagenPreviewBinding

// Miniaturas de las imagenes elegidas: locales (sin subir) o ya guardadas (URL)
class ImagenPreviewAdapter(
    private var imagenes: MutableList<Any>,
    private val alQuitar: (Int) -> Unit
) : RecyclerView.Adapter<ImagenPreviewAdapter.ImagenViewHolder>() {

    inner class ImagenViewHolder(val binding: ItemImagenPreviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagenViewHolder {
        val binding = ItemImagenPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImagenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImagenViewHolder, position: Int) {
        val item = imagenes[position] // Uri local (recien elegida) o String (URL ya subida)
        Glide.with(holder.binding.imgPreview).load(item).into(holder.binding.imgPreview)
        holder.binding.btnQuitarImagen.setOnClickListener { alQuitar(position) }
    }

    override fun getItemCount(): Int = imagenes.size

    fun actualizarLista(nuevaLista: MutableList<Any>) {
        imagenes = nuevaLista
        notifyDataSetChanged()
    }
}
