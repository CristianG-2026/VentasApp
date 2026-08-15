package pe.idat.ventasapp.Vendedor.Catalogo

import android.net.Uri
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await

// CRUD de productos contra la coleccion "productos" de Firestore
class ProductoRepository {

    private val coleccion = Firebase.firestore.collection("productos")
    private val storage = Firebase.storage

    // Crea el producto y sube todas sus imagenes a Firebase Storage
    suspend fun agregar(producto: Producto, imagenes: List<Uri>): String {
        val documento = coleccion.document()
        val urls = subirImagenes(documento.id, imagenes)
        val productoFinal = producto.copy(
            id = documento.id,
            vendedorId = VendedorSesion.idVendedorActual(),
            imagenes = urls
        )
        documento.set(productoFinal).await()
        return documento.id
    }

    // Actualiza los datos del producto y agrega imagenes nuevas (si el vendedor eligio mas)
    suspend fun actualizar(producto: Producto, imagenesNuevas: List<Uri>) {
        val urlsNuevas = subirImagenes(producto.id, imagenesNuevas)
        val productoFinal = producto.copy(imagenes = producto.imagenes + urlsNuevas)
        coleccion.document(producto.id).set(productoFinal).await()
    }

    suspend fun listarPorVendedor(vendedorId: String = VendedorSesion.idVendedorActual()): List<Producto> {
        val snapshot = coleccion.whereEqualTo("vendedorId", vendedorId).get().await()
        return snapshot.toObjects(Producto::class.java)
    }

    suspend fun obtener(productoId: String): Producto? {
        val documento = coleccion.document(productoId).get().await()
        return documento.toObject(Producto::class.java)
    }

    suspend fun eliminar(productoId: String) {
        coleccion.document(productoId).delete().await()
    }

    // Video 40/41: fijar o quitar la promocion de un producto ya creado
    suspend fun actualizarPromocion(productoId: String, enPromocion: Boolean, precioPromocional: Double) {
        coleccion.document(productoId).update(
            mapOf(
                "enPromocion" to enPromocion,
                "precioPromocional" to precioPromocional
            )
        ).await()
    }

    private suspend fun subirImagenes(productoId: String, imagenes: List<Uri>): List<String> {
        val urls = mutableListOf<String>()
        imagenes.forEachIndexed { indice, uri ->
            val nombreArchivo = "productos/$productoId/img_${System.currentTimeMillis()}_$indice.jpg"
            val referencia = storage.reference.child(nombreArchivo)
            referencia.putFile(uri).await()
            urls.add(referencia.downloadUrl.await().toString())
        }
        return urls
    }
}
