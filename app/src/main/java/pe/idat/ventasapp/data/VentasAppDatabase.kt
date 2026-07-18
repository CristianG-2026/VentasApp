package pe.idat.ventasapp.data

import android.content.Context

// Punto de acceso unico a la base de datos SQLite
class VentasAppDatabase private constructor(context: Context) {

    private val dbHelper = VentasAppDbHelper(context.applicationContext)
    private val db = dbHelper.writableDatabase

    fun vendedorDao() = VendedorDao(db)
    fun productoDao() = ProductoDao(db)
    fun ordenDao() = OrdenDao(db)
    fun reseniaDao() = ReseniaDao(db)

    companion object {
        @Volatile
        private var INSTANCIA: VentasAppDatabase? = null

        fun obtenerInstancia(context: Context): VentasAppDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = VentasAppDatabase(context)
                INSTANCIA = instancia
                instancia
            }
        }
    }
}
