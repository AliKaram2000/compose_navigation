package com.aeinae.composenavigation

import android.R
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SignUpApp()
        }
    }
}


sealed class ScreenRoute(val route: String) {
    object SignUp : ScreenRoute("signup")
    object Login : ScreenRoute("login")
    object Home : ScreenRoute("home")
}


@Composable
fun SignUpApp() {
    val navController = rememberNavController()
    var registeredUsername by remember { mutableStateOf("") }
    var registeredPassword by remember { mutableStateOf("") }

    NavHost(
        navController = navController,
        startDestination = ScreenRoute.SignUp.route
    ) {
        composable(ScreenRoute.SignUp.route) {
            val ctx = LocalContext.current
            SignUpUI { username, pw, confirmPw ->
                when {
                    username.isBlank() || pw.isBlank() || confirmPw.isBlank() ->
                        Toast.makeText(ctx, "All fields must be filled", Toast.LENGTH_SHORT).show()
                    pw != confirmPw ->
                        Toast.makeText(ctx, "Passwords do not match", Toast.LENGTH_SHORT).show()
                    else -> {
                        registeredUsername = username
                        registeredPassword = pw
                        navController.navigate(ScreenRoute.Login.route)
                    }
                }
            }
        }
        composable(ScreenRoute.Login.route) {
            val ctx = LocalContext.current
            LoginUI { username, pw ->
                if (username == registeredUsername && pw == registeredPassword) {
                    navController.navigate(ScreenRoute.Home.route)
                } else {
                    Toast.makeText(ctx, "Invalid username or password", Toast.LENGTH_SHORT).show()
                }
            }
        }
        composable(ScreenRoute.Home.route) {
            HomeUI(
                username = registeredUsername,
                onLogout = {
                    navController.popBackStack(ScreenRoute.SignUp.route, inclusive = false)
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpUI(onSignUp: (String, String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sign Up") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("UserName") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(value = confirmPw, onValueChange = { confirmPw = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation())
                Button(onClick = { onSignUp(username, password, confirmPw) }) {
                    Text("Sign Up")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginUI(onLogin: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Login") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("UserName") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation())
                Button(onClick = { onLogin(username, password) }) {
                    Text("Login")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeUI(username: String, onLogout: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Home") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Hello $username", fontWeight = FontWeight.Bold)
                Button(onClick = { onLogout() }) {
                    Text("Logout")
                }
            }
        }
    }
}