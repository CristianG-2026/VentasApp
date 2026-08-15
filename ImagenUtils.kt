package pe.idat.ventasapp.Vendedor.Catalogo

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

// Convierte la foto de camara (Bitmap) a un archivo temporal con Uri, igual que la galeria
object ImagenUtils {

    fun bitmapATempUri(context: Context, bitmap: Bitmap): Uri {
        val carpeta = File(context.cacheDir, "imagenes_temp")
        if (!carpeta.exists()) carpeta.mkdirs()
        val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { salida ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }
}
