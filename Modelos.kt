package pe.idat.ventasapp.Vendedor.Catalogo

// Documento de la coleccion "categorias" en Firestore
data class Categoria(
    val id: String = "",
    val nombre: String = "",
    val imagenUrl: String = "",
    val vendedorId: String = ""
)

// Documento de la coleccion "productos" en Firestore
data class Producto(
    val id: String = "",
    val vendedorId: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0,
    val categoriaId: String = "",
    val categoriaNombre: String = "",
    val imagenes: List<String> = emptyList(),
    val enPromocion: Boolean = false,
    val precioPromocional: Double = 0.0
) {
    // Precio que se le debe mostrar al cliente ahora mismo
    fun precioFinal(): Double = if (enPromocion && precioPromocional > 0) precioPromocional else precio
}
