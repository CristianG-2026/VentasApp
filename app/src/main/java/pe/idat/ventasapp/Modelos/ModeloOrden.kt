package pe.idat.ventasapp.Modelos

/*Modelo que representa una orden de compra confirmada por un cliente.
* Se guarda en Firebase Realtime Database bajo el nodo "Ordenes".
* "productos" contiene el detalle de cada producto comprado.*/
data class ModeloOrden(
    var idOrden: String = "",
    var idCliente: String = "",
    var nombreCliente: String = "",
    var fecha: String = "",
    var tiempo: Long = 0,
    var total: Double = 0.0,
    var estado: String = "Pendiente",
    var productos: HashMap<String, ModeloItemCarrito> = HashMap()
)
