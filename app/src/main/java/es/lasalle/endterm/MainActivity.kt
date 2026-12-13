package es.lasalle.endterm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import es.lasalle.endterm.ui.auth.LoginScreen
import es.lasalle.endterm.ui.theme.EndtermTheme
import kotlinx.coroutines.delay
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import es.lasalle.endterm.data.session.SessionManager
import kotlinx.coroutines.flow.first
import es.lasalle.endterm.ui.series.ShowsScreen
import androidx.compose.runtime.rememberCoroutineScope
import es.lasalle.endterm.data.series.ShowDatabase
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import es.lasalle.endterm.data.series.ShowEntity
import es.lasalle.endterm.ui.series.ShowDetailScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EndtermTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val navController = rememberNavController()
                val coroutineScope = rememberCoroutineScope()
                val selectedShow = remember { mutableStateOf<ShowEntity?>(null) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            LaunchedEffect(Unit) {
                                val hasSession = sessionManager.isLoggedIn.first()
                                delay(2_000)

                                navController.navigate(if (hasSession) "home" else "login") {
                                    popUpTo("splash") {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }

                            SplashScreen(modifier = Modifier.fillMaxSize())
                        }

                        composable("login") {
                            LoginScreen(
                                modifier = Modifier.fillMaxSize(),
                                onLoginSuccess = {
                                    navController.navigate("home") {
                                        popUpTo("login") {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable("home") {
                            ShowsScreen(
                                modifier = Modifier.fillMaxSize(),
                                onLogout = {
                                    coroutineScope.launch {
                                        ShowDatabase.getInstance(context).showDao().deleteAll()
                                        sessionManager.clearSession()

                                        navController.navigate("login") {
                                            popUpTo("home") {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                onShowClick = { show ->
                                    selectedShow.value = show
                                    navController.navigate("detail")
                                }
                            )
                        }
                        composable("detail") {
                            val show = selectedShow.value

                            if (show != null) {
                                ShowDetailScreen(
                                    show = show,
                                    onBack = { navController.popBackStack() },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "▶",
                fontSize = 56.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ShowStream",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Descubre tu próxima serie",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashPreview() {
    EndtermTheme {
        SplashScreen(modifier = Modifier.fillMaxSize())
    }
}