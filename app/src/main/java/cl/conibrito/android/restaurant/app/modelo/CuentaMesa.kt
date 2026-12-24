package cl.conibrito.android.restaurant.app.modelo

import kotlin.math.roundToInt

/**
 * administra la cuenta de la mesa, su lista de platos la propina opcional (10%).
 */
class CuentaMesa(
    val mesa: Int
) {
    // private protege la lista
    // val impide reasignar la variable, pero MutableList sí permite agregar cosas
    private val _items: MutableList<ItemMesa> = mutableListOf()

    // var porque el cliente puede activar o desactivar la propina con el Switch.
    var aceptaPropina: Boolean = true

    /**
     * agrega un plato creando primero el objeto ItemMesa.
     * sobrecarga de metodo: delega al otro agregarItem() para no repetir logica.
     */
    fun agregarItem(itemMenu: ItemMenu, cantidad: Int) {
        agregarItem(ItemMesa(itemMenu, cantidad))
    }

    /**
     * agrega directamente un objeto ItemMesa existente a la lista de la mesa.
     */
    fun agregarItem(itemMesa: ItemMesa) {
        _items.add(itemMesa)
    }

    /**
     * suma los subtotales de todos los ítems de la mesa (monto sin propina).
     */
    fun calcularTotalSinPropina(): Int {
        return _items.sumOf { item -> item.calcularSubtotal() }
    }

    /**
     * calcula el 10% de propina solo si el cliente lo indica.
     */
    fun calcularPropina(): Int {
        return if (aceptaPropina) {
            (calcularTotalSinPropina() * 0.10).roundToInt()
        } else {
            0
        }
    }

    /**
     * retorna el monto final a pagar sumando comida y propina.
     */
    fun calcularTotalConPropina(): Int {
        return calcularTotalSinPropina() + calcularPropina()
    }
}
