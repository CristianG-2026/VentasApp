package pe.idat.ventasapp.Vendedor.Catalogo

import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

// Envuelve camara y galeria, permitiendo elegir una o varias imagenes
class SelectorImagenes(
    private val activity: AppCompatActivity,
    private val alElegirImagenes: (List<Uri>) -> Unit
) {

    private val lanzadorGaleria = activity.registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris -> if (uris.isNotEmpty()) alElegirImagenes(uris) }

    private val lanzadorCamara = activity.registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val uri = ImagenUtils.bitmapATempUri(activity, bitmap)
            alElegirImagenes(listOf(uri))
        }
    }

    fun abrirGaleria() = lanzadorGaleria.launch("image/*")

    fun abrirCamara() = lanzadorCamara.launch(null)

    // Dialogo simple para elegir el origen de la imagen
    fun mostrarSelector() {
        val opciones = arrayOf("Tomar foto", "Elegir de galeria")
        AlertDialog.Builder(activity)
            .setTitle("Agregar imagen")
            .setItems(opciones) { _, indice ->
                if (indice == 0) abrirCamara() else abrirGaleria()
            }
            .show()
    }
}
