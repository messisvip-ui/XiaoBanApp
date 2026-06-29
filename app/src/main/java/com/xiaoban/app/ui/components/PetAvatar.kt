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
fun petDrawableRes(species: String, level: Int = 1): Int {
    val stage = petGrowthStageIndex(level)
    return when (species) {
        "cat" -> when (stage) {
            1 -> R.drawable.pet_cat_juzi_stage_1
            2 -> R.drawable.pet_cat_juzi_stage_2
            3 -> R.drawable.pet_cat_juzi_stage_3
            else -> R.drawable.pet_cat_juzi_stage_4
        }
        "dog" -> when (stage) {
            1 -> R.drawable.pet_dog_doudou_stage_1
            2 -> R.drawable.pet_dog_doudou_stage_2
            3 -> R.drawable.pet_dog_doudou_stage_3
            else -> R.drawable.pet_dog_doudou_stage_4
        }
        "rabbit" -> when (stage) {
            1 -> R.drawable.pet_rabbit_tuantuan_stage_1
            2 -> R.drawable.pet_rabbit_tuantuan_stage_2
            3 -> R.drawable.pet_rabbit_tuantuan_stage_3
            else -> R.drawable.pet_rabbit_tuantuan_stage_4
        }
        "hamster" -> when (stage) {
            1 -> R.drawable.pet_hamster_qiuqiu_stage_1
            2 -> R.drawable.pet_hamster_qiuqiu_stage_2
            3 -> R.drawable.pet_hamster_qiuqiu_stage_3
            else -> R.drawable.pet_hamster_qiuqiu_stage_4
        }
        "cactus" -> when (stage) {
            1 -> R.drawable.pet_cactus_cici_stage_1
            2 -> R.drawable.pet_cactus_cici_stage_2
            3 -> R.drawable.pet_cactus_cici_stage_3
            else -> R.drawable.pet_cactus_cici_stage_4
        }
        "plant" -> when (stage) {
            1 -> R.drawable.pet_plant_yeye_stage_1
            2 -> R.drawable.pet_plant_yeye_stage_2
            3 -> R.drawable.pet_plant_yeye_stage_3
            else -> R.drawable.pet_plant_yeye_stage_4
        }
        else -> R.drawable.pet_cat_juzi_stage_1
    }
}

fun petGrowthStageIndex(level: Int): Int = when {
    level <= 5 -> 1
    level <= 15 -> 2
    level <= 25 -> 3
    else -> 4
}

@DrawableRes
fun accessoryDrawableRes(accessoryIdOrIconRes: String?): Int? = when (accessoryIdOrIconRes) {
    "starry_beret", "accessory_starry_beret" -> R.drawable.accessory_starry_beret
    "teacher_scarf", "accessory_teacher_scarf" -> R.drawable.accessory_teacher_scarf
    "cloud_glasses", "accessory_cloud_glasses" -> R.drawable.accessory_cloud_glasses
    "moon_badge", "accessory_moon_badge" -> R.drawable.accessory_moon_badge
    "leaf_blanket", "accessory_leaf_blanket" -> R.drawable.accessory_leaf_blanket
    "sunflower_pin", "accessory_sunflower_pin" -> R.drawable.accessory_sunflower_pin
    "bubble_backpack", "accessory_bubble_backpack" -> R.drawable.accessory_bubble_backpack
    "cozy_lamp", "accessory_cozy_lamp" -> R.drawable.accessory_cozy_lamp
    else -> null
}

@Composable
fun PetAvatar(
    species: String,
    name: String,
    level: Int = 1,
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
            painter = painterResource(id = petDrawableRes(species, level)),
            contentDescription = "$name 头像",
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            contentScale = ContentScale.Fit
        )
    }
}
