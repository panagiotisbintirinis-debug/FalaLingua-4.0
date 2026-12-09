package com.falalingua.app

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.falalingua.app.ui.MainAppScaffold
import com.falalingua.app.ui.theme.BrandCoral
import com.falalingua.app.ui.theme.BrandCream
import com.falalingua.app.ui.theme.BrandNavy
import com.falalingua.app.ui.theme.BrandTeal
import com.falalingua.app.ui.theme.FalaLinguaTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        setContent {
            FalaLinguaTheme {
                var showLaunchIntro by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(1400)
                    showLaunchIntro = false
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    MainAppScaffold()

                    AnimatedVisibility(
                        visible = showLaunchIntro,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AppOpeningSplashScreen(
                            onContinueNow = { showLaunchIntro = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppOpeningSplashScreen(
    onContinueNow: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }

    val logoScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.78f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splashScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BrandNavy,
                        BrandTeal,
                        BrandCream
                    )
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f),
                modifier = Modifier
                    .size(132.dp)
                    .scale(logoScale)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.falalingua_logo),
                        contentDescription = "FalaLingua",
                        modifier = Modifier
                            .size(106.dp)
                            .clip(RoundedCornerShape(26.dp))
                    )
                }
            }

            Text(
                text = "FalaLingua",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = BrandCoral
            ) {
                Text(
                    text = "v7.1 • Erasmus pt-PT",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }

            Text(
                text = "Αυτί Πρώτα • Υποχρεωτική Προφορά • Spoken SRS",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onContinueNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = BrandNavy
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Έναρξη Μαθήματος",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
