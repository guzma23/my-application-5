package com.example.myapplication5

import android.os.Bundle
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.myapplication5.ui.theme.MyApplication5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplication5Theme {
                var pantalla by remember { mutableStateOf("login") }

                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    when (pantalla) {
                        "login" -> LoginScreen(
                            modifier = Modifier.padding(padding),
                            onLoginSuccess = { pantalla = "registro" }
                        )
                        "registro" -> RegistroScreen(
                            modifier = Modifier.padding(padding),
                            onLogout = { pantalla = "login" },
                            onIrAGalla = { pantalla = "galla" }
                        )
                        "galla" -> GallaScreen(
                            modifier = Modifier.padding(padding),
                            onBack = { pantalla = "registro" }
                        )
                    }
                }
            }
        }
    }
}

// --- 1. PANTALLA DE LOGIN ---
@Composable
fun LoginScreen(modifier: Modifier = Modifier, onLoginSuccess: () -> Unit) {
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFFF0F2F5)).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Bienvenido", style = MaterialTheme.typography.headlineLarge, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = usuario, onValueChange = { usuario = it }, label = { Text("Usuario") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (usuario.trim() == "admin" && password.trim() == "1234") onLoginSuccess()
                else mensaje = "❌ Credenciales incorrectas"
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
        ) {
            Text("Iniciar Sesión", fontSize = 18.sp)
        }
        if (mensaje.isNotEmpty()) {
            Text(mensaje, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 16.dp))
        }
    }
}

// --- 2. PANTALLA DE REGISTRO ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(modifier: Modifier = Modifier, onLogout: () -> Unit, onIrAGalla: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var sexo by remember { mutableStateOf("Masculino") }
    var resultado by remember { mutableStateOf("") }

    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item {
            Text("Formulario de Registro", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF388E3C))
            Spacer(Modifier.height(20.dp))
        }
        item {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
        item {
            Text("Sexo:", modifier = Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(sexo == "Masculino", onClick = { sexo = "Masculino" })
                Text("M")
                Spacer(Modifier.width(20.dp))
                RadioButton(sexo == "Femenino", onClick = { sexo = "Femenino" })
                Text("F")
            }
            Spacer(Modifier.height(16.dp))
        }
        item {
            Button(onClick = onIrAGalla, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))) {
                Text("Ir a Pantalla Galla")
            }
            Spacer(Modifier.height(12.dp))
        }
        item {
            Button(onClick = { resultado = "Registrado: $nombre ($sexo)" }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))) {
                Text("Registrar")
            }
        }
        if (resultado.isNotEmpty()) {
            item { Text(resultado, modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold) }
        }
        item {
            TextButton(onClick = onLogout) { Text("Cerrar Sesión", color = Color.Red) }
        }
    }
}

// --- 3. PANTALLA: GALLA (CORREGIDA CON VIDEO LOCAL Y TEXTO) ---
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GallaScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    var showPopup by remember { mutableStateOf(false) }

    val imagenesBanner = listOf(
        "https://images.unsplash.com/photo-1550745165-9bc0b252726f?q=80&w=1000",
        "https://images.unsplash.com/photo-1587620962725-abab7fe55159?q=80&w=1000",
        "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?q=80&w=1000"
    )

    val pagerState = rememberPagerState(pageCount = { imagenesBanner.size })

    Column(modifier = modifier.fillMaxSize()) {
        // Banner Horizontal
        Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = imagenesBanner[page],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Row(Modifier.height(20.dp).fillMaxWidth().align(Alignment.BottomCenter), horizontalArrangement = Arrangement.Center) {
                repeat(imagenesBanner.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) Color.White else Color.Gray
                    Box(modifier = Modifier.padding(4.dp).size(8.dp).background(color, shape = CircleShape))
                }
            }
        }

        Column(modifier = Modifier.weight(1f).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Reproductor de Video Local", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            // Reproductor VideoView
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.Black),
                factory = { context ->
                    VideoView(context).apply {
                        val videoPath = "android.resource://${context.packageName}/${R.raw.dross}"
                        setVideoPath(videoPath)

                        val mediaController = MediaController(context)
                        mediaController.setAnchorView(this)
                        setMediaController(mediaController)

                        setOnPreparedListener { it.start() }
                        setOnCompletionListener { it.start() }
                    }
                }
            )

            Spacer(Modifier.height(24.dp))

            // --- TEXTO ACTUALIZADO ---
            Text(
                text = "Video de creador de contenido enojado porque el chat no le habla",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))
            Button(onClick = { showPopup = true }) { Text("Detalles Extra") }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = Color(0xFFE1BEE7)) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("© 2026 - Desarrollo Móvil IUE", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
            }
        }
    }

    if (showPopup) {
        AlertDialog(
            onDismissRequest = { showPopup = false },
            confirmButton = { Button(onClick = { showPopup = false }) { Text("OK") } },
            title = { Text("Info") },
            text = { Text("Estás viendo el video y el banner deslizable.") }
        )
    }
}