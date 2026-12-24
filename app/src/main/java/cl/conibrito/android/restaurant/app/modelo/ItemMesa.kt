package cl.conibrito.android.restaurant.app.modelo

/**
 * Representa un plato elegido en una mesa y la cantidad solicitada.
 */
class ItemMesa(
    val itemMenu: ItemMenu,
    var cantidad: Int
) {
    /**
     * Calcula el subtotal multiplicando la cantidad por el precio unitario.
     * Convierte el precio desde String a Int de forma segura (devuelve 0 si no es válido).
     */
    fun calcularSubtotal(): Int {
        val precioUnitario = itemMenu.precio.toIntOrNull() ?: 0
        return cantidad * precioUnitario
    }
}
