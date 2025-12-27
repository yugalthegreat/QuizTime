package com.example.quiztime.presentation.dashboard.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.quiztime.R

@Composable
fun TopicCard(
    modifier: Modifier = Modifier,
    topicName: String,
    imageUrl: String,
    onTopicCardClick: () -> Unit
) {
    Box {

        Card(modifier = modifier.clickable { onTopicCardClick() }) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Icon(
                    modifier = Modifier
                        .padding(bottom = 5.dp)
                        .size(20.dp),
                    painter = painterResource(R.drawable.ic_smart_display),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
        TopicImage(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(100.dp)
                .padding(end = 10.dp)
                .offset(y = (-20).dp),
            imageUrl = imageUrl
        )
    }
}

@Composable
private fun TopicImage(
    modifier: Modifier = Modifier,
    imageUrl: String
) {

    val context = LocalContext.current
    val imageRequest = ImageRequest.Builder(context)
        .data(imageUrl)
        .crossfade(true)
        .build()

    AsyncImage(
        model = imageRequest,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.placeholder_1),
        error = painterResource(R.drawable.placeholder_1),
        contentDescription = null,
        alignment = Alignment.TopCenter
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewTopicCard() {
    TopicCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        topicName = "Android",
        imageUrl = "https://www.devopsschool.com/blog/wp-content/uploads/2022/03/android-1.png",
        onTopicCardClick = {}
    )
}