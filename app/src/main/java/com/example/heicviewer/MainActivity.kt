package com.example.heicviewer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.decodeBitmap
import com.example.heicviewer.ui.theme.HeicViewerTheme
import androidx.core.graphics.createBitmap

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HeicViewerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HeicImageDisplayer(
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
fun HeicImageDisplayer(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center // Center the image in the available space
    ) {
        // Get the current context, which is needed to access resources
        val context = LocalContext.current


        val assetManager = context.assets
        val inputStream = assetManager.open("image.heic")

        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true // Only decode bounds, not the full image
        BitmapFactory.decodeStream(inputStream, null, options)
        val mimeType = options.outMimeType // Returns the MIME type (e.g., "image/jpeg", "image/png")
        Log.d("HeicImageDisplayer" , "Mime type: $mimeType")

        inputStream.reset()
        /* does not work
        val source = ImageDecoder.createSource(inputStream.readAllBytes())
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val mime = info.mimeType
            Log.d("HeicImageDisplayer", "Decoder Mime type: $mime")
        }*/
        /* works kind of - rotation not correct though */
        inputStream.reset()
        val bitmap: Bitmap = BitmapFactory.decodeStream(inputStream)

        Image(
            bitmap = bitmap.asImageBitmap(), // Convert the Android Bitmap to a Compose ImageBitmap
            contentDescription = "A sample HEIC image", // Important for accessibility
            modifier = Modifier.fillMaxSize(), // Make the image fill the Box
            contentScale = ContentScale.Fit // Ensures the whole image is visible
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HeicImageDisplayerPreview() {
    HeicViewerTheme {
        // You can have a simple placeholder for previews if the image doesn't load
        Text("Image will be displayed here")
    }
}