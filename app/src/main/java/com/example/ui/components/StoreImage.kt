package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.ImageCompressionHelper

@Composable
fun AdaptiveStoreImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fallbackDrawableRes: Int? = null,
    fallbackComposable: @Composable () -> Unit
) {
    val context = LocalContext.current
    val dataBytes = remember(imageUrl) {
        ImageCompressionHelper.decodeDataUriBytes(imageUrl)
    }
    val modelData: Any? = remember(imageUrl, dataBytes) {
        dataBytes ?: imageUrl?.takeIf { it.isNotBlank() }
    }

    if (modelData != null) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(modelData)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                if (fallbackDrawableRes != null) {
                    Image(
                        painter = painterResource(id = fallbackDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = modifier
                    )
                } else {
                    fallbackComposable()
                }
            },
            error = {
                if (fallbackDrawableRes != null) {
                    Image(
                        painter = painterResource(id = fallbackDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = modifier
                    )
                } else {
                    fallbackComposable()
                }
            }
        )
    } else if (fallbackDrawableRes != null) {
        Image(
            painter = painterResource(id = fallbackDrawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        fallbackComposable()
    }
}
