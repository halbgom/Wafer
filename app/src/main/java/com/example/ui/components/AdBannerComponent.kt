package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdBannerComponent(
    isProUser: Boolean = false,
    appliedPromoCode: String? = null,
    modifier: Modifier = Modifier
) {
    val isPro = isProUser || !appliedPromoCode.isNullOrBlank()
    if (!isPro) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { context ->
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = "ca-app-pub-3940256099942544/6300978111"
                        try {
                            loadAd(AdRequest.Builder().build())
                        } catch (_: Exception) {
                            // Catch potential initialization or network errors silently
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
