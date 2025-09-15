package com.example.practicas

import android.R.attr.enabled
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticasTheme {
                Practica()
            }
        }
    }
}

@Composable
fun Practica() {
    var texto by remember { mutableStateOf("") } //String mostrado
    var resultado by remember { mutableStateOf("") } //Resultado

    Column(
        modifier = Modifier.fillMaxSize().padding(30.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = texto,
            fontSize = 60.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            maxLines = 1
        )
        Text(
            text = resultado,
            fontSize = 45.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Botones
        val botones = listOf(
            listOf("C", "(", ")", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("<-", "0", ".", "=")
        )

        Column (
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            botones.forEach { fila ->
                Row(
                    modifier = Modifier.fillMaxWidth().
                    height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    fila.forEach { simbolo ->
                        Box(
                            modifier = Modifier.
                            weight(1f).
                            aspectRatio(1f)
                        ) {
                            if (simbolo.isNotEmpty()) {
                                Button(
                                    onClick = {
                                        when (simbolo) {
                                            "C" -> {
                                                texto = ""
                                                resultado = ""
                                            }

                                            "<-" -> {
                                                if (texto.isNotEmpty()) {
                                                    texto = texto.dropLast(1)
                                                }
                                            }

                                            "=" -> {
                                                try {
                                                    resultado = evaluar(texto).toString()
                                                } catch (e: Exception) {
                                                    resultado = "Error"
                                                }
                                            }

                                            else -> texto += simbolo
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF5C6BC0),
                                        contentColor = Color.White
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                                ) {
                                    Text(text = simbolo, fontSize = 24.sp)
                                }
                            } else {
                            }
                        }
                    }
                }
            }
        }
    }
}

fun evaluar(expr: String): Double {
    val tokens = Regex("([()+\\-*/])|([0-9]+(\\.[0-9]+)?)")
        .findAll(expr)
        .map { it.value }
        .toList()

    val valores = ArrayDeque<Double>()
    val ops = ArrayDeque<String>()

    fun aplicarOp() {
        val b = valores.removeLast()
        val a = valores.removeLast()
        when (ops.removeLast()) {
            "+" -> valores.addLast(a + b)
            "-" -> valores.addLast(a - b)
            "*" -> valores.addLast(a * b)
            "/" -> valores.addLast(a / b)
        }
    }

    val prioridad = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2)

    for (t in tokens) {
        when {
            t.matches(Regex("[0-9.]+")) -> valores.addLast(t.toDouble())
            t == "(" -> ops.addLast(t)
            t == ")" -> {
                while (ops.isNotEmpty() && ops.last() != "(") aplicarOp()
                ops.removeLast()
            }
            t in prioridad -> {
                while (ops.isNotEmpty() && ops.last() in prioridad &&
                    prioridad[t]!! <= prioridad[ops.last()]!!
                ) {
                    aplicarOp()
                }
                ops.addLast(t)
            }
        }
    }
    while (ops.isNotEmpty()) aplicarOp()

    return valores.last()
}