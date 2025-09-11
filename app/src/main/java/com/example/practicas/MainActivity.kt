package com.example.practicas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.unit.dp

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
    var texto by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(
        modifier = Modifier.
        fillMaxSize().
        padding(10.dp, 10.dp, 10.dp, 30.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row() {
            Text(
                text = "Nombre: "
            )
        }
        Row() {
            TextField(
                value = texto,
                onValueChange = { texto = it }
            )
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(0.dp, 0.dp, 0.dp, 0.dp),
            horizontalArrangement = Arrangement.Absolute.Center
        ) {
            Button(
                onClick = {
                    Toast.makeText(
                    context,
                    textos = texto,
                    Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(Color.Yellow),
            ) {
                Text("Enviar", color = Color.Black)
            }
        }
    }

}
