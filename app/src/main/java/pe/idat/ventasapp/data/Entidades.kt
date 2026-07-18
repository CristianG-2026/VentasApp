package pe.idat.ventasapp.data

// Tabla: vendedores
data class Vendedor(
    val id: Long = 0,
    val nombres: String,
    val email: String,
    val password: String,
    val nombreTienda: String = "Mi tienda"
)

// Tabla: productos
data class Producto(
    val id: Long = 0,
    val vendedorId: Long,
    val nombre: String,
    val descripcion: String = "",
    val precio: Double,
    val stock: Int
)

// Tabla: ordenes
data class Orden(
    val id: Long = 0,
    val vendedorId: Long,
    val cliente: String,
    val total: Double,
    val estado: String = "Pendiente",
    val fecha: String
)

// Tabla: resenias
data class Resenia(
    val id: Long = 0,
    val vendedorId: Long,
    val autor: String,
    val comentario: String,
    val calificacion: Int
)
