package pe.idat.ventasapp.data

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Consultas SQL para la tabla vendedores
class VendedorDao(private val db: SQLiteDatabase) {

    suspend fun insertar(vendedor: Vendedor): Long = withContext(Dispatchers.IO) {
        val valores = ContentValues().apply {
            put("nombres", vendedor.nombres)
            put("email", vendedor.email)
            put("password", vendedor.password)
            put("nombre_tienda", vendedor.nombreTienda)
        }
        db.insert("vendedores", null, valores)
    }

    suspend fun login(email: String, password: String): Vendedor? = withContext(Dispatchers.IO) {
        db.rawQuery(
            "SELECT * FROM vendedores WHERE email = ? AND password = ? LIMIT 1",
            arrayOf(email, password)
        ).use { cursor -> if (cursor.moveToFirst()) cursor.aVendedor() else null }
    }

    suspend fun obtenerPorId(id: Long): Vendedor? = withContext(Dispatchers.IO) {
        db.rawQuery("SELECT * FROM vendedores WHERE id = ? LIMIT 1", arrayOf(id.toString()))
            .use { cursor -> if (cursor.moveToFirst()) cursor.aVendedor() else null }
    }

    suspend fun obtenerPorEmail(email: String): Vendedor? = withContext(Dispatchers.IO) {
        db.rawQuery("SELECT * FROM vendedores WHERE email = ? LIMIT 1", arrayOf(email))
            .use { cursor -> if (cursor.moveToFirst()) cursor.aVendedor() else null }
    }

    suspend fun obtenerPrimero(): Vendedor? = withContext(Dispatchers.IO) {
        db.rawQuery("SELECT * FROM vendedores ORDER BY id ASC LIMIT 1", null)
            .use { cursor -> if (cursor.moveToFirst()) cursor.aVendedor() else null }
    }

    private fun Cursor.aVendedor() = Vendedor(
        id = getLong(getColumnIndexOrThrow("id")),
        nombres = getString(getColumnIndexOrThrow("nombres")),
        email = getString(getColumnIndexOrThrow("email")),
        password = getString(getColumnIndexOrThrow("password")),
        nombreTienda = getString(getColumnIndexOrThrow("nombre_tienda"))
    )
}

// Consultas SQL para la tabla productos
class ProductoDao(private val db: SQLiteDatabase) {

    suspend fun insertar(producto: Producto): Long = withContext(Dispatchers.IO) {
        val valores = ContentValues().apply {
            put("vendedor_id", producto.vendedorId)
            put("nombre", producto.nombre)
            put("descripcion", producto.descripcion)
            put("precio", producto.precio)
            put("stock", producto.stock)
        }
        db.insert("productos", null, valores)
    }

    suspend fun obtenerPorVendedor(vendedorId: Long): List<Producto> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<Producto>()
        db.rawQuery(
            "SELECT * FROM productos WHERE vendedor_id = ? ORDER BY id DESC",
            arrayOf(vendedorId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) lista.add(cursor.aProducto())
        }
        lista
    }

    suspend fun contarPorVendedor(vendedorId: Long): Int = withContext(Dispatchers.IO) {
        db.rawQuery(
            "SELECT COUNT(*) FROM productos WHERE vendedor_id = ?",
            arrayOf(vendedorId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    }

    private fun Cursor.aProducto() = Producto(
        id = getLong(getColumnIndexOrThrow("id")),
        vendedorId = getLong(getColumnIndexOrThrow("vendedor_id")),
        nombre = getString(getColumnIndexOrThrow("nombre")),
        descripcion = getString(getColumnIndexOrThrow("descripcion")),
        precio = getDouble(getColumnIndexOrThrow("precio")),
        stock = getInt(getColumnIndexOrThrow("stock"))
    )
}

// Consultas SQL para la tabla ordenes
class OrdenDao(private val db: SQLiteDatabase) {

    suspend fun insertar(orden: Orden): Long = withContext(Dispatchers.IO) {
        val valores = ContentValues().apply {
            put("vendedor_id", orden.vendedorId)
            put("cliente", orden.cliente)
            put("total", orden.total)
            put("estado", orden.estado)
            put("fecha", orden.fecha)
        }
        db.insert("ordenes", null, valores)
    }

    suspend fun obtenerPorVendedor(vendedorId: Long): List<Orden> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<Orden>()
        db.rawQuery(
            "SELECT * FROM ordenes WHERE vendedor_id = ? ORDER BY id DESC",
            arrayOf(vendedorId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) lista.add(cursor.aOrden())
        }
        lista
    }

    suspend fun contarPorVendedor(vendedorId: Long): Int = withContext(Dispatchers.IO) {
        db.rawQuery(
            "SELECT COUNT(*) FROM ordenes WHERE vendedor_id = ?",
            arrayOf(vendedorId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    }

    private fun Cursor.aOrden() = Orden(
        id = getLong(getColumnIndexOrThrow("id")),
        vendedorId = getLong(getColumnIndexOrThrow("vendedor_id")),
        cliente = getString(getColumnIndexOrThrow("cliente")),
        total = getDouble(getColumnIndexOrThrow("total")),
        estado = getString(getColumnIndexOrThrow("estado")),
        fecha = getString(getColumnIndexOrThrow("fecha"))
    )
}

// Consultas SQL para la tabla resenias
class ReseniaDao(private val db: SQLiteDatabase) {

    suspend fun insertar(resenia: Resenia): Long = withContext(Dispatchers.IO) {
        val valores = ContentValues().apply {
            put("vendedor_id", resenia.vendedorId)
            put("autor", resenia.autor)
            put("comentario", resenia.comentario)
            put("calificacion", resenia.calificacion)
        }
        db.insert("resenias", null, valores)
    }

    suspend fun obtenerPorVendedor(vendedorId: Long): List<Resenia> = withContext(Dispatchers.IO) {
        val lista = mutableListOf<Resenia>()
        db.rawQuery(
            "SELECT * FROM resenias WHERE vendedor_id = ? ORDER BY id DESC",
            arrayOf(vendedorId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) lista.add(cursor.aResenia())
        }
        lista
    }

    suspend fun contarPorVendedor(vendedorId: Long): Int = withContext(Dispatchers.IO) {
        db.rawQuery(
            "SELECT COUNT(*) FROM resenias WHERE vendedor_id = ?",
            arrayOf(vendedorId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getInt(0) else 0 }
    }

    private fun Cursor.aResenia() = Resenia(
        id = getLong(getColumnIndexOrThrow("id")),
        vendedorId = getLong(getColumnIndexOrThrow("vendedor_id")),
        autor = getString(getColumnIndexOrThrow("autor")),
        comentario = getString(getColumnIndexOrThrow("comentario")),
        calificacion = getInt(getColumnIndexOrThrow("calificacion"))
    )
}
