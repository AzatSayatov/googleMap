package com.example.map

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedSliding(
    isVisible: Boolean = false,

    ){

    val density = LocalDensity.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically {
                with(density){0.dp.roundToPx()}
            },
            exit = slideOutVertically {
                with(density){0.dp.roundToPx()}
            },
            modifier = Modifier.align(Alignment.BottomCenter)

        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth() // Занимает всю ширину
                    .height(200.dp) // Фиксированная высота для примера
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Это анимированный View!")
                    Spacer(Modifier.height(8.dp))
                    Text("Я плавно появляюсь и исчезаю.")
                }
            }
        }
    }

}