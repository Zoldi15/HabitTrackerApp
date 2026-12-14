package com.example.habittrackerapp.utils

import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.ImageView
import com.example.habittrackerapp.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

object ImageUtils {

    suspend fun loadProfileImage(
        imageView: ImageView,
        imageUrl: String?,
        imageBase64: String?
    ) {
        if (!imageBase64.isNullOrBlank()) {
            try {
                val cleanBase64 = imageBase64.substringAfter("base64,")
                val decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (!imageUrl.isNullOrBlank()) {
            val fullUrl = if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                imageUrl
            } else {
                "${RetrofitClient.BASE_URL.removeSuffix("/")}/${imageUrl.removePrefix("/")}"
            }

            try {
                val bitmap = withContext(Dispatchers.IO) {
                    val inputStream = URL(fullUrl).openStream()
                    BitmapFactory.decodeStream(inputStream)
                }
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
