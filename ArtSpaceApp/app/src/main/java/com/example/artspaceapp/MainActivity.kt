package com.example.artspaceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArtSpaceApp()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ArtSpaceApp(artViewModel: ArtViewModel = viewModel()) {
    val artwork by artViewModel.uiState.collectAsState()
    val previous = { artViewModel.previousArtwork() }
    val next = { artViewModel.nextArtwork() }

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF315D4A))) {
        Surface(color = Color(0xFFFAF8F3)) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp)
            ) {
                if (maxWidth > maxHeight) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        ArtworkImage(artwork, Modifier.weight(1f).fillMaxHeight())
                        ArtworkInfo(artwork, previous, next, Modifier.weight(1f))
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        ArtworkImage(artwork, Modifier.weight(1f).fillMaxWidth())
                        ArtworkInfo(artwork, previous, next, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
fun ArtworkImage(artwork: ArtUiState, modifier: Modifier = Modifier) {
    val painter = painterResource(artwork.image)
    val size = painter.intrinsicSize

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painter,
            contentDescription = stringResource(artwork.title),
            modifier = Modifier
                .shadow(5.dp)
                .background(Color.White)
                .padding(14.dp)
                .aspectRatio(size.width / size.height)
        )
    }
}

@Composable
fun ArtworkInfo(
    artwork: ArtUiState,
    previous: () -> Unit,
    next: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(artwork.title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(artwork.artist),
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = previous, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.previous))
            }
            Button(onClick = next, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.next))
            }
        }
    }
}
