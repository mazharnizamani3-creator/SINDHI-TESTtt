package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep

/**
 * Classy developer signature footer matching the Smart Sindh title typography:
 * muted Deep Emerald "Created by" + Warm Gold accented "Mazhar".
 */
@Composable
fun DeveloperSignatureFooter(
    modifier: Modifier = Modifier,
    topPadding: Dp = 10.dp,
    bottomPadding: Dp = 16.dp,
    showDivider: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth(0.36f)
                    .padding(bottom = 10.dp),
                color = GoldAccent.copy(alpha = 0.38f)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            EnglishText(
                text = "Created by",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 14.sp,
                    letterSpacing = 0.4.sp
                ),
                color = EmeraldDark.copy(alpha = 0.72f),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(5.dp))
            EnglishText(
                text = "Mazhar",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                ),
                color = GoldDeep,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        EnglishText(
            text = "Smart Sindh • Knowledge • Opportunity • Community",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = EmeraldDark.copy(alpha = 0.45f),
            fontWeight = FontWeight.Medium
        )
    }
}
