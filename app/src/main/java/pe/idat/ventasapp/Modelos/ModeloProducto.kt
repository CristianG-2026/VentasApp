package pe.idat.ventasapp.Modelos

import com.google.firebase.database.DataSnapshot

/*Modelo que representa un producto publicado por un vendedor.
* Se guarda en Firebase Realtime Database bajo el nodo "Productos".
* Propiedades con valores por defecto porque Firebase necesita un
* constructor vacío para poder deserializar el objeto.*/
data class ModeloProducto(
    var idProducto: String = "",
    var idVendedor: String = "",
    var nombreVendedor: String = "",
    var nombre: String = "",
    var descripcion: String = "",
    var precio: Double = 0.0,
    var stock: Long = 0,
    var imagenUrl: String = "",
    var imagenBase64: String = "",
    var tiempo: Long = 0
) {
    companion object {
        private const val MAX_IMAGEN_BASE64 = 650_000

        /*
         * Convierte datos antiguos o parcialmente dañados sin cerrar la app.
         * Firebase puede devolver números como Long, Double o String según
         * cómo se creó originalmente cada producto.
         */
        fun desdeSnapshot(snapshot: DataSnapshot): ModeloProducto? {
            return try {
                val id = snapshot.texto("idProducto").ifBlank {
                    snapshot.key.orEmpty()
                }
                if (id.isBlank()) return null

                val base64Original = snapshot.texto("imagenBase64")
                val imagenCodificada = base64Original
                    .substringAfter("base64,", base64Original)
                    .takeIf { it.length <= MAX_IMAGEN_BASE64 }
                    .orEmpty()

                ModeloProducto(
                    idProducto = id,
                    idVendedor = snapshot.texto("idVendedor"),
                    nombreVendedor = snapshot.texto("nombreVendedor"),
                    nombre = snapshot.texto("nombre"),
                    descripcion = snapshot.texto("descripcion"),
                    precio = snapshot.numeroDouble("precio").coerceAtLeast(0.0),
                    stock = snapshot.numeroLong("stock").coerceAtLeast(0L),
                    imagenUrl = snapshot.texto("imagenUrl"),
                    imagenBase64 = imagenCodificada,
                    tiempo = snapshot.numeroLong("tiempo")
                )
            } catch (_: Exception) {
                null
            }
        }

        private fun DataSnapshot.texto(campo: String): String {
            return child(campo).value?.toString()?.trim().orEmpty()
        }

        private fun DataSnapshot.numeroDouble(campo: String): Double {
            return when (val valor = child(campo).value) {
                is Number -> valor.toDouble()
                is String -> valor.replace(",", ".").toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        }

        private fun DataSnapshot.numeroLong(campo: String): Long {
            return when (val valor = child(campo).value) {
                is Number -> valor.toLong()
                is String -> valor.replace(",", ".").toDoubleOrNull()?.toLong() ?: 0L
                else -> 0L
            }
        }
    }
}
