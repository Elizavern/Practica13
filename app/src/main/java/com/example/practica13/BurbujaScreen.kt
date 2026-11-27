package com.example.practica13

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sqrt

@Composable
fun BurbujaScreen(sensorManager: SensorManager) {

    // Valores recibidos del acelerometro
    var ejeX by remember { mutableFloatStateOf(0f) }
    var ejeY by remember { mutableFloatStateOf(0f) }
    var ejeZ by remember { mutableFloatStateOf(0f) }

    var magnitud by remember { mutableFloatStateOf(0f) }
    var sacudida by remember { mutableStateOf(false) }
    var sensorDisponible by remember { mutableStateOf(true) }

    // Cambiar color de fondo cuando se detecta sacudida
    val colorFondo by animateColorAsState(
        targetValue = if (sacudida) Color(0xFFFFCDD2)
        else Color(0xFF303030),
        label = "colorFondo"
    )

    // Restaurar el fondo despues de la sacudida
    LaunchedEffect(sacudida) {
        if (sacudida) {
            delay(1200)
            sacudida = false
        }
    }

    DisposableEffect(sensorManager) {

        val acelerometro =
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        sensorDisponible = acelerometro != null

        var ultimaSacudida = 0L

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent?) {

                val valores = event?.values ?: return

                // Otener las 3 coordenadas
                ejeX = valores[0]
                ejeY = valores[1]
                ejeZ = valores[2]

                // Calcular magnitud de la aceleración
                magnitud = sqrt(
                    ejeX * ejeX +
                            ejeY * ejeY +
                            ejeZ * ejeZ
                )

                // La detección de la sacudida en base a la aceleración
                val umbralSacudida = 18f
                val tiempoActual = System.currentTimeMillis()

                if (
                    magnitud > umbralSacudida &&
                    tiempoActual - ultimaSacudida > 1000
                ) {
                    sacudida = true
                    ultimaSacudida = tiempoActual
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
            }
        }

        if (acelerometro != null) {
            sensorManager.registerListener(
                listener,
                acelerometro,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    // Movimiento del indicador circular según X y Y
    val desplazamientoX = (-ejeX * 8f).coerceIn(-90f, 90f)
    val desplazamientoY = (ejeY * 8f).coerceIn(-90f, 90f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorFondo)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {

        Text(
            text = "Nivel de Burbuja",
            color = Color.White,
            fontSize = 26.sp,
            style = MaterialTheme.typography.headlineMedium
        )

        if (!sensorDisponible) {
            Text(
                text = "No hay acelerometro disponible (?)",
                color = Color.White
            )
        } else {

            // Representacion circular del nivel de burbuja
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .background(Color.Black, CircleShape)
                    .border(3.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {

                // Círculo central de referencia
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(2.dp, Color.Red, CircleShape)
                )

                Box(
                    modifier = Modifier
                        .offset(
                            x = desplazamientoX.dp,
                            y = desplazamientoY.dp
                        )
                        .size(22.dp)
                        .background(Color.Green, CircleShape)
                )
            }

            // Lecturas de los tres ejes
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Eje X: %.2f m/s²".format(ejeX),
                    color = Color.White,
                    fontSize = 19.sp
                )

                Text(
                    text = "Eje Y: %.2f m/s²".format(ejeY),
                    color = Color.White,
                    fontSize = 19.sp
                )

                Text(
                    text = "Eje Z: %.2f m/s²".format(ejeZ),
                    color = Color.White,
                    fontSize = 19.sp
                )

                Text(
                    text = "Magnitud: %.2f m/s²".format(magnitud),
                    color = Color.White,
                    fontSize = 17.sp
                )
            }

            // Mensaje despues de sacudida
            if (sacudida) {
                Text(
                    text = "SACUDIDA DETECTADA",
                    color = Color.Red,
                    fontSize = 22.sp,
                    style = MaterialTheme.typography.titleLarge
                )
            } else {
                Text(
                    text = "Para sacudir mueve o inclina el dispositivo",
                    color = Color.LightGray,
                    fontSize = 16.sp
                )
            }
        }
    }
}