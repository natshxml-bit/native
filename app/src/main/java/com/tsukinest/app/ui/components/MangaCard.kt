package com.tsukinest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tsukinest.app.data.model.MangaItem

private val PillBg = Color.Black.copy(alpha = 0.7f)
private val ScrimBrush = Brush.verticalGradient(
    colors = listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent),
    start = Offset(0f, Float.POSITIVE_INFINITY),
    end = Offset(0f, 0f)
)

@Composable
private fun TypeBadge(type: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PillBg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = type,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RatingPill(rating: String) {
    if (rating == "0" || rating == "?") return
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PillBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.width(10.dp))
        Text(rating, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ChapterPill(chapter: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PillBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color(0xFFD4D4D4), modifier = Modifier.width(10.dp))
        Text(chapter, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun HotNewBadge(isHot: Boolean, isNew: Boolean) {
    if (isHot) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFEF4444))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) { Text("HOT", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
    } else if (isNew) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF10B981))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) { Text("NEW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
    }
}

/** Poster with the standard scrim + badge layout used across Home's horizontal rows. */
@Composable
fun MangaCard(item: MangaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.width(120.dp).clickable { onClick() }) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            AsyncImage(
                model = item.thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(ScrimBrush))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TypeBadge(item.type)
                RatingPill(item.rating)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                ChapterPill(item.latestChapter)
                HotNewBadge(item.isHot, item.isNew)
            }
        }
        Text(
            text = item.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD4D4D4),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/** Card with a large rank number overlay, used for Top Harian/Mingguan/All-time rows. */
@Composable
fun Top10Card(item: MangaItem, rank: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.width(160.dp).clickable { onClick() }, verticalAlignment = Alignment.Bottom) {
        Text(
            text = rank.toString(),
            color = Color(0xFF262626),
            fontSize = 64.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(end = (-16).dp)
        )
        Column(modifier = Modifier.width(105.dp)) {
            Box(
                modifier = Modifier
                    .width(105.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                AsyncImage(
                    model = item.thumb,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.fillMaxSize().background(ScrimBrush))
                Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                    RatingPill(item.rating)
                }
                Box(modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)) {
                    ChapterPill(item.latestChapter)
                }
            }
            Text(
                text = item.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD4D4D4),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** Grid variant that fills its cell width, used by Explore and Search screens. */
@Composable
fun MangaGridCard(item: MangaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick)
        ) {
            AsyncImage(
                model = item.thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(ScrimBrush))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TypeBadge(item.type)
                RatingPill(item.rating)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                ChapterPill(item.latestChapter)
                HotNewBadge(item.isHot, item.isNew)
            }
        }
        Text(
            text = item.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD4D4D4),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
