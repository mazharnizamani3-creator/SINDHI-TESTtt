package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.EmeraldDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    language: AppLanguage,
    onTimeout: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000L)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDark)
    ) {
        Image(
            painter = painterResource(R.drawable.smart_sindh_splash),
            contentDescription = "Smart Sindh",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
