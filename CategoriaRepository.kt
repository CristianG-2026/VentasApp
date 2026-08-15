package pe.idat.ventasapp.Vendedor.Catalogo

import android.net.Uri
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await

// CRUD de categorias contra la coleccion "categorias" de Firestore
class CategoriaRepository {

    private val coleccion = Firebase.firestore.collection("categorias")
    private val storage = Firebase.storage

    suspend fun agregar(nombre: String, imagenUri: Uri?): String {
        val documento = coleccion.document()
        val urlImagen = if (imagenUri != null) {
            subirImagen(imagenUri, "categorias/${documento.id}.jpg")
        } else {
            ""
        }
        val categoria = Categoria(
            id = documento.id,
            nombre = nombre,
            imagenUrl = urlImagen,
            vendedorId = VendedorSesion.idVendedorActual()
        )
        documento.set(categoria).await()
        return documento.id
    }

    suspend fun listar(): List<Categoria> {
        val snapshot = coleccion.get().await()
        return snapshot.toObjects(Categoria::class.java)
    }

    suspend fun eliminar(categoriaId: String) {
        coleccion.document(categoriaId).delete().await()
    }

    private suspend fun subirImagen(uri: Uri, ruta: String): String {
        val referencia = storage.reference.child(ruta)
        referencia.putFile(uri).await()
        return referencia.downloadUrl.await().toString()
    }
}
