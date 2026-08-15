package pe.idat.ventasapp.Modelos

/*Modelo que representa un producto dentro del carrito de compras
* o dentro de una orden ya confirmada.
* Se guarda bajo "Usuarios/uid/Carrito" y también dentro de "Ordenes/idOrden/productos".*/
data class ModeloItemCarrito(
    var idProducto: String = "",
    var idVendedor: String = "",
    var nombre: String = "",
    var precio: Double = 0.0,
    var cantidad: Long = 1,
    var imagenUrl: String = ""
)
