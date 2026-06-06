package com.xiaoban.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.xiaoban.app.R

@DrawableRes
fun petDrawableRes(species: String): Int = when (species) {
    "cat" -> R.drawable.pet_cat_juzi
    "dog" -> R.drawable.pet_dog_doudou
    "rabbit" -> R.drawable.pet_rabbit_tuantuan
    "hamster" -> R.drawable.pet_hamster_qiuqiu
    "cactus" -> R.drawable.pet_cactus_cici
    "plant" -> R.drawable.pet_plant_yeye
    else -> R.drawable.pet_cat_juzi
}

@Composable
fun PetAvatar(
    species: String,
    name: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = petDrawableRes(species)),
            contentDescription = "$name 头像",
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            contentScale = ContentScale.Fit
        )
    }
}
