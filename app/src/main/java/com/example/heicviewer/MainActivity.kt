package com.example.heicviewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.core.copy
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.heicviewer.ui.theme.HeicViewerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HeicViewerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FilePickerImageDisplayer(
                        modifier = Modifier
                            .padding(innerPadding) // Respects system bars
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun FilePickerImageDisplayer(modifier: Modifier = Modifier) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    // State to hold the decoded Bitmap
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    // --- FIX: Define errorMessage as a state variable ---
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // --- FIX: Define and calculate isHeicSupported ---
    val isHeicSupported = remember { ImageDecoder.isMimeTypeSupported("image/heic") }

    // This is the modern way to handle activity results (like picking a file)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            // The user has selected a file. The result is its Uri.
            imageUri = uri
            // Clear previous results
            bitmap = null
            errorMessage = null
        }
    )    // When the imageUri state changes, this block will run to decode the new image
    imageUri?.let {
        try {
            val source = ImageDecoder.createSource(context.contentResolver, it)
            bitmap = ImageDecoder.decodeBitmap(source)
            Log.v("FilePicker", "Successfully decoded image from URI: $it")
        } catch (e: Exception) {
            Log.e("FilePicker", "Failed to decode image", e)
            bitmap = null // Clear bitmap on error
            errorMessage = "Failed to decode image."
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isHeicSupported) "This device reports HEIC support." else "This device does NOT report HEIC support.",
            color = if (isHeicSupported) Color.Green.copy(alpha = 0.8f) else Color.Red,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        // Display the image or an error message
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Selected image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                // Show the error message if one exists
                errorMessage?.let {
                    Text(text = it, color = Color.Red)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Always show the button
        Button(
            onClick = {
                // Launch the file picker, asking for image files
                launcher.launch("image/*")
            },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Open Image From Device")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FilePickerPreview() {
    HeicViewerTheme {
        Text("App with a button to open images.")
    }
}