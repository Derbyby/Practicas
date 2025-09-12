package com.example.practicas

import android.R.attr.enabled
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.practicas.ui.theme.PracticasTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticasTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Practica()
                }
            }
        }
    }
}

@Composable
fun Practica() {
    var texto by remember { mutableStateOf("") } //Ingreso quincenal
    var texto1 by remember { mutableStateOf("") } //ISR calculado
    var texto2 by remember { mutableStateOf("") } //Ingreso neto
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.
        fillMaxSize().
        padding(10.dp, 10.dp, 10.dp, 30.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row() {
            Image(
                painter = painterResource(id = R.drawable.isr),
                contentDescription = "isr"
            )
        }
//        Row() {
//            Text(
//                text = "Ingreso quincenal"
//            )
//        }
        Row(modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 10.dp)) {
            TextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Ingreso quincenal") },
                placeholder = { Text("Escriba su ingreso") }
            )
        }
        Row(modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 10.dp)) {
            Button(
                onClick = {
                    focusManager.clearFocus()

                    if (texto.isNotEmpty()) {
                        try{
                            val ingreso = texto.toFloat()
                            val isr = calcularISRQuincenal(ingreso)
                            val neto = ingreso - isr
                            texto1 = String.format(Locale.US,"%.2f", isr)
                            texto2 = neto.toString()
                        } catch (e: NumberFormatException) {
                            texto1 = "Número inválido"
                            texto2 = "Número inválido"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(Color.Blue),
            ) {
                Text("Enviar", color = Color.White)
            }
        }
        Row(modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 20.dp)) {
            TextField(
                value = texto1,
                onValueChange = { texto1 = it },
                label = { Text("Cantidad de ISR")},
                readOnly = true
            )
        }
        Row(modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 20.dp)) {
            TextField(
                value = texto2,
                onValueChange = { texto2 = it },
                label = { Text("Sueldo real estimado") },
                readOnly = true
            )
        }
    }
}


    // Definición de un rango ISR
    data class RangoISR(
        val inferior: Float,
        val superior: Float?,   // null significa "en adelante"
        val cuotaFija: Float,
        val porcentaje: Float   // en %
    )

// Tabla ISR quincenal 2025
    val tablaISRQuincenal2025 = listOf(
        RangoISR(0.01f, 368.10f, 0.00f, 1.92f),
        RangoISR(368.11f, 3124.35f, 7.05f, 6.40f),
        RangoISR(3124.36f, 5490.75f, 183.45f, 10.88f),
        RangoISR(5490.76f, 6382.80f, 441.00f, 16.00f),
        RangoISR(6382.81f, 7641.90f, 583.65f, 17.92f),
        RangoISR(7641.91f, 15412.80f, 809.25f, 21.36f),
        RangoISR(15412.81f, 24292.65f, 2469.15f, 23.52f),
        RangoISR(24292.66f, 46378.50f, 4557.75f, 30.00f),
        RangoISR(46378.51f, 61838.10f, 11183.40f, 32.00f),
        RangoISR(61838.11f, 185514.30f, 16130.55f, 34.00f),
        RangoISR(185514.31f, null, 58180.35f, 35.00f) // null = en adelante
    )

    // Función para calcular ISR quincenal con base en la tabla
    fun calcularISRQuincenal(ingreso: Float): Float {
        for (r in tablaISRQuincenal2025) {
            if ((ingreso >= r.inferior) && (r.superior == null || ingreso <= r.superior)) {
                val excedente = ingreso - r.inferior
                return r.cuotaFija + excedente * (r.porcentaje / 100f)
            }
        }
        return 0f
    }
