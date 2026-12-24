package cl.conibrito.android.restaurant.app

import android.os.Bundle
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import cl.conibrito.android.restaurant.app.modelo.CuentaMesa
import cl.conibrito.android.restaurant.app.modelo.ItemMenu
import cl.conibrito.android.restaurant.app.modelo.ItemMesa
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // formateador de moneda para pesos chilenos (ej: $36.000), sin decimales
    private val formatoMonedaCLP: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).apply {
            maximumFractionDigits = 0
        }

    // objetos del modelo (logica del negocio)
    private lateinit var cuentaMesa: CuentaMesa
    private lateinit var itemMesaPastel: ItemMesa
    private lateinit var itemMesaCazuela: ItemMesa

    // vistas que actualizaremos dinamicamente
    private lateinit var tvSubtotalPastel: TextView
    private lateinit var tvSubtotalCazuela: TextView
    private lateinit var tvTotalComida: TextView
    private lateinit var tvMontoPropina: TextView
    private lateinit var tvTotalFinal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // evita que la interfaz quede tapada por la barra de estado o de navegacion
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barrasSistema = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(
                barrasSistema.left,
                barrasSistema.top,
                barrasSistema.right,
                barrasSistema.bottom
            )
            insets
        }

        inicializarModelo()
        vincularVistas()
        configurarEventos()
        actualizarMontosEnPantalla()
    }

    /**
     * Crea los platos de la carta, los items iniciales (cantidad 0) y la cuenta de la mesa 1.
     */
    private fun inicializarModelo() {
        val pastelDeChoclo = ItemMenu("Pastel de Choclo", "12000")
        val cazuela = ItemMenu("Cazuela", "10000")

        itemMesaPastel = ItemMesa(pastelDeChoclo, 0)
        itemMesaCazuela = ItemMesa(cazuela, 0)

        cuentaMesa = CuentaMesa(mesa = 1)
        cuentaMesa.agregarItem(itemMesaPastel)
        cuentaMesa.agregarItem(itemMesaCazuela)
    }

    /**
     * enlaza las propiedades de kotlin con las vistas definidas en activity_main.xml.
     */
    private fun vincularVistas() {
        tvSubtotalPastel = findViewById(R.id.tvSubtotalPastel)
        tvSubtotalCazuela = findViewById(R.id.tvSubtotalCazuela)
        tvTotalComida = findViewById(R.id.tvTotalComida)
        tvMontoPropina = findViewById(R.id.tvMontoPropina)
        tvTotalFinal = findViewById(R.id.tvTotalFinal)
    }

    /**
     * cambios de texto (TextChanged) y del Switch (CheckedChange)
     * para recalcular inmediatamente todos los valores en pantalla.
     */
    private fun configurarEventos() {
        val etCantidadPastel = findViewById<EditText>(R.id.etCantidadPastel)
        val etCantidadCazuela = findViewById<EditText>(R.id.etCantidadCazuela)
        val swPropina = findViewById<Switch>(R.id.swPropina)

        etCantidadPastel.doAfterTextChanged { texto ->
            val nuevaCantidad = texto.toString().toIntOrNull() ?: 0
            itemMesaPastel.cantidad = nuevaCantidad
            actualizarMontosEnPantalla()
        }

        etCantidadCazuela.doAfterTextChanged { texto ->
            val nuevaCantidad = texto.toString().toIntOrNull() ?: 0
            itemMesaCazuela.cantidad = nuevaCantidad
            actualizarMontosEnPantalla()
        }

        swPropina.setOnCheckedChangeListener { _, aceptaPropina ->
            cuentaMesa.aceptaPropina = aceptaPropina
            actualizarMontosEnPantalla()
        }
    }

    /**
     * consulta los totales al modelo y los muestra en pantalla en formato de pesos chilenos.
     */
    private fun actualizarMontosEnPantalla() {
        tvSubtotalPastel.text = formatoMonedaCLP.format(itemMesaPastel.calcularSubtotal())
        tvSubtotalCazuela.text = formatoMonedaCLP.format(itemMesaCazuela.calcularSubtotal())

        val totalComida = cuentaMesa.calcularTotalSinPropina()
        val montoPropina = cuentaMesa.calcularPropina()
        val montoAPagar = cuentaMesa.calcularTotalConPropina()

        tvTotalComida.text = formatoMonedaCLP.format(totalComida)
        tvMontoPropina.text = formatoMonedaCLP.format(montoPropina)
        tvTotalFinal.text = formatoMonedaCLP.format(montoAPagar)
    }
}
