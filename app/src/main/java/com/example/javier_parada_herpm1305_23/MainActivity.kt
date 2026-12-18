
package com.example.javier_parada_herpm1305_23

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.math.BigInteger

class MainActivity : AppCompatActivity() {

    private lateinit var rgConversion: RadioGroup
    private lateinit var etNumeroConversion: EditText
    private lateinit var tvResultadoConversion: TextView

    private lateinit var rgSistema: RadioGroup
    private lateinit var etNumero1: EditText
    private lateinit var etNumero2: EditText
    private lateinit var tvResultadoOperacion: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        inicializarComponentes()
        configurarEventos()
    }

    private fun inicializarComponentes() {

        rgConversion = findViewById(R.id.rgConversion)
        etNumeroConversion = findViewById(R.id.etNumeroConversion)
        tvResultadoConversion = findViewById(R.id.tvResultadoConversion)

        rgSistema = findViewById(R.id.rgSistema)
        etNumero1 = findViewById(R.id.etNumero1)
        etNumero2 = findViewById(R.id.etNumero2)
        tvResultadoOperacion = findViewById(R.id.tvResultadoOperacion)
    }

    private fun configurarEventos() {

        findViewById<Button>(R.id.btnConvertir).setOnClickListener {
            convertirNumero()
        }

        findViewById<Button>(R.id.btnSumar).setOnClickListener {
            realizarOperacion(true)
        }

        findViewById<Button>(R.id.btnRestar).setOnClickListener {
            realizarOperacion(false)
        }
    }

    // CONVERSIONES ENTRE SISTEMAS NUMERICOS

    private fun convertirNumero() {

        val numero = etNumeroConversion.text.toString().trim()

        etNumeroConversion.error = null

        if (numero.isEmpty()) {
            etNumeroConversion.error = "Ingresa un número"
            etNumeroConversion.requestFocus()
            return
        }

        try {

            val resultado = when (rgConversion.checkedRadioButtonId) {

                R.id.rbDecimalBinario -> {

                    val valor = numero.toLongOrNull()
                        ?: throw IllegalArgumentException(
                            "Ingresa un número decimal entero válido"
                        )

                    convertirDecimalABinario(valor)
                }

                R.id.rbBinarioDecimal -> {

                    if (!numero.matches(Regex("[01]+"))) {
                        throw IllegalArgumentException(
                            "El número binario solo puede contener 0 y 1"
                        )
                    }

                    numero.toLongOrNull(2)?.toString()
                        ?: throw IllegalArgumentException(
                            "El número binario es demasiado grande"
                        )
                }

                else -> throw IllegalArgumentException(
                    "Selecciona un tipo de conversión"
                )
            }

            tvResultadoConversion.text = "Resultado: $resultado"

        } catch (e: IllegalArgumentException) {

            mostrarErrorConversion(e.message ?: "Número inválido")

        }
    }

    private fun convertirDecimalABinario(numero: Long): String {

        return if (numero < 0) {
            "-" + BigInteger.valueOf(numero).abs().toString(2)
        } else {
            numero.toString(2)
        }
    }

    // OPERACIONES ARITMETICAS

    private fun realizarOperacion(esSuma: Boolean) {

        val numero1 = etNumero1.text.toString().trim()
        val numero2 = etNumero2.text.toString().trim()

        etNumero1.error = null
        etNumero2.error = null

        if (numero1.isEmpty()) {
            etNumero1.error = "Ingresa el primer número"
            etNumero1.requestFocus()
            return
        }

        if (numero2.isEmpty()) {
            etNumero2.error = "Ingresa el segundo número"
            etNumero2.requestFocus()
            return
        }

        try {

            val esBinario =
                rgSistema.checkedRadioButtonId == R.id.rbBinario

            val valor1 = convertirEntrada(numero1, esBinario, etNumero1)
            val valor2 = convertirEntrada(numero2, esBinario, etNumero2)

            val resultado = if (esSuma) {
                Math.addExact(valor1, valor2)
            } else {
                Math.subtractExact(valor1, valor2)
            }

            val resultadoFinal = if (esBinario) {
                convertirDecimalABinario(resultado)
            } else {
                resultado.toString()
            }

            val operacion = if (esSuma) "+" else "-"

            tvResultadoOperacion.text =
                "Resultado: $numero1 $operacion $numero2 = $resultadoFinal"

        } catch (e: ArithmeticException) {

            mostrarErrorOperacion(
                "El resultado supera el límite numérico permitido"
            )

        } catch (e: IllegalArgumentException) {

            mostrarErrorOperacion(
                e.message ?: "Los números ingresados no son válidos"
            )

        }
    }

    private fun convertirEntrada(
        numero: String,
        esBinario: Boolean,
        campo: EditText
    ): Long {

        if (esBinario) {

            if (!numero.matches(Regex("[01]+"))) {
                campo.error = "Solo se permiten los dígitos 0 y 1"
                campo.requestFocus()

                throw IllegalArgumentException(
                    "El sistema binario solo admite 0 y 1"
                )
            }

            return numero.toLongOrNull(2)
                ?: throw IllegalArgumentException(
                    "El número binario es demasiado grande"
                )

        } else {

            if (!numero.matches(Regex("-?\\d+"))) {
                campo.error = "Ingresa un número decimal entero"
                campo.requestFocus()

                throw IllegalArgumentException(
                    "El sistema decimal solo admite números enteros"
                )
            }

            return numero.toLongOrNull()
                ?: throw IllegalArgumentException(
                    "El número decimal es demasiado grande"
                )
        }
    }

    // MENSAJES DE ERROR

    private fun mostrarErrorConversion(mensaje: String) {

        tvResultadoConversion.text = "Resultado: -"

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun mostrarErrorOperacion(mensaje: String) {

        tvResultadoOperacion.text = "Resultado: -"

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }
}
