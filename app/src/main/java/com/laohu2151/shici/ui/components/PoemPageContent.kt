package com.laohu2151.shici.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.laohu2151.shici.data.Poem
import com.laohu2151.shici.ui.theme.InkBlack
import com.laohu2151.shici.ui.theme.InkMuted
import com.laohu2151.shici.ui.theme.InkSoft

@Composable
fun PoemPageContent(
    poem: Poem,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed story-matched Chinese ink-wash illustration
        InkWashArtwork(
            theme = poem.theme,
            seed = poem.id,
            animate = true,
            modifier = Modifier.fillMaxSize()
        )

        // Centered / lower-balanced iOS 27 Liquid Glass card (one poem per page)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 128.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                glassAlpha = 0.64f,
                blurRadius = 28.dp,
                backdrop = {
                    InkWashArtwork(
                        theme = poem.theme,
                        seed = poem.id,
                        animate = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 26.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Classical Poem (古诗原文)
                    Text(
                        text = poem.poem,
                        style = MaterialTheme.typography.displaySmall,
                        color = InkBlack,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.28f),
                        thickness = 1.dp,
                        color = InkBlack.copy(alpha = 0.12f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Modern Vernacular (白话意境)
                    Text(
                        text = "「${poem.vernacular}」",
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSoft,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Attribution (出处与作者)
                    val attr = buildString {
                        append("—— ")
                        if (poem.author.isNotBlank()) {
                            append(poem.author)
                            if (poem.title.isNotBlank()) append(" ")
                        }
                        append(poem.title)
                    }
                    Text(
                        text = attr,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
