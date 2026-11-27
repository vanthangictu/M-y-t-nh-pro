package com.example.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Thanh tiêu đề màu xanh, tự tránh thanh trạng thái (tai thỏ, camera đục lỗ)
@Composable
fun AppHeader(
    title: String,
    onSettings: (() -> Unit)? = null,
    content: @Composable () -> Unit = {}
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .background(cs.primary)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                color = cs.onPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (onSettings != null) {
                Text(
                    "⚙",
                    modifier = Modifier
                        .clickable(onClick = onSettings)
                        .padding(8.dp),
                    color = cs.onPrimary,
                    fontSize = 24.sp
                )
            }
        }
        content()
    }
}

// Các tab nằm trong thanh tiêu đề: (ký hiệu, nhãn)
@Composable
fun HeaderTabs(items: List<Pair<String, String>>, selected: Int, onSelect: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        items.forEachIndexed { i, item ->
            val active = i == selected
            val alpha = if (active) 1f else 0.7f
            Column(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(i) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    item.first,
                    color = cs.onPrimary.copy(alpha = alpha),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    item.second,
                    color = cs.onPrimary.copy(alpha = alpha),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(3.dp)
                        .background(
                            if (active) cs.onPrimary else Color.Transparent,
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    }
}
