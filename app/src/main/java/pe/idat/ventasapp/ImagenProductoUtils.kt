package pe.idat.ventasapp

import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.bumptech.glide.Glide

/*Carga de forma uniforme imágenes URL o imágenes comprimidas guardadas en Firebase.*/
object ImagenProductoUtils {

    fun cargar(
        imageView: ImageView,
        imagenUrl: String,
        imagenBase64: String,
        @DrawableRes placeholder: Int
    ) {
        Glide.with(imageView).clear(imageView)
        imageView.setImageResource(placeholder)

        when {
            imagenBase64.isNotBlank() -> {
                /*
                 * Glide decodifica el Data URL fuera del hilo principal.
                 * La versión anterior convertía Base64 aquí mismo y podía
                 * cerrar el cliente al cargar varias tarjetas.
                 */
                Glide.with(imageView)
                    .load("data:image/jpeg;base64,$imagenBase64")
                    .override(600, 600)
                    .centerCrop()
                    .placeholder(placeholder)
                    .error(placeholder)
                    .into(imageView)
            }

            imagenUrl.isNotBlank() -> {
                Glide.with(imageView)
                    .load(imagenUrl)
                    .override(600, 600)
                    .centerCrop()
                    .placeholder(placeholder)
                    .error(placeholder)
                    .into(imageView)
            }
        }
    }
}
