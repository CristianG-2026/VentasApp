package pe.idat.ventasapp.Vendedor.Catalogo

import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

// Vendedor de prueba fijo mientras no este lista la autenticacion real
object VendedorSesion {

    const val VENDEDOR_PRUEBA_ID = "vendedor_demo"

    // Cambia solo a devolver el usuario real de Firebase Auth cuando el login este listo
    fun idVendedorActual(): String {
        return Firebase.auth.currentUser?.uid ?: VENDEDOR_PRUEBA_ID
    }
}
