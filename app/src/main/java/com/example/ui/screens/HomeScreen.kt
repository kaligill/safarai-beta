package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.example.navigation.Screen
import com.example.ui.theme.ContentGray
import com.example.ui.theme.DeepOceanBlue
import com.example.ui.theme.DeepContrastBlue
import com.example.ui.theme.IceBlue
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WarmMediumGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigate: (Screen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Welcome Back!",
                    color = OffWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Your safety toolkit for visa sponsorship and job checks.",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = IceBlue,
                modifier = Modifier.size(30.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Documents",
                value = "3/5",
                icon = Icons.Default.Description,
                color = SageGreen,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Profile",
                value = "80%",
                icon = Icons.Default.Speed,
                color = IceBlue,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Saved",
                value = "12",
                icon = Icons.Default.Bookmark,
                color = WarningGold,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Quick Actions",
                color = OffWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            LazyVerticalGrid(
                cells = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.heightIn(min = 280.dp)
            ) {
                items(homeActionItems) { item ->
                    ActionCard(
                        title = item.title,
                        icon = item.icon,
                        color = item.color,
                        onClick = { onNavigate(item.screen) }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Premium tools",
                color = OffWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            PremiumFeatureCard(
                title = "Full CV rewrite",
                description = "Get a complete CV rewrite for stronger European applications.",
                onClick = { onNavigate(Screen.Settings) }
            )
            PremiumFeatureCard(
                title = "Auto apply assistant",
                description = "One-tap application drafts and follow-up tracking.",
                onClick = { onNavigate(Screen.Settings) }
            )
            PremiumFeatureCard(
                title = "Verified sponsor jobs",
                description = "Access curated job listings from trusted sponsors.",
                onClick = { onNavigate(Screen.JobFeed) }
            )
            PremiumFeatureCard(
                title = "Priority alerts",
                description = "Receive fast warnings for visa or job risks.",
                onClick = { onNavigate(Screen.Settings) }
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Text(text = value, color = OffWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = title, color = ContentGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, color.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(28.dp))
            Text(text = title, color = OffWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(text = "Tap to explore", color = ContentGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PremiumFeatureCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, WarningGold.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = WarningGold, modifier = Modifier.size(20.dp))
                Text(text = "Premium", color = WarningGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(text = title, color = OffWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = description, color = ContentGray, fontSize = 13.sp)
            Text(text = "Unlock in Settings", color = IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private data class ActionItem(
    val title: String,
    val icon: ImageVector,
    val color: androidx.compose.ui.graphics.Color,
    val screen: Screen
)

private val homeActionItems = listOf(
    ActionItem(
        title = "Check a Job Offer",
        icon = Icons.Default.Work,
        color = DeepOceanBlue,
        screen = Screen.FakeJobChecker
    ),
    ActionItem(
        title = "Analyze My CV",
        icon = Icons.Default.Description,
        color = IceBlue,
        screen = Screen.CvAnalyzer
    ),
    ActionItem(
        title = "Find Visa-Sponsor Jobs",
        icon = Icons.Default.Flight,
        color = SageGreen,
        screen = Screen.JobFeed
    ),
    ActionItem(
        title = "Saved Reports",
        icon = Icons.Default.Folder,
        color = WarningGold,
        screen = Screen.SavedReports
    ),
    ActionItem(
        title = "Safety Tips",
        icon = Icons.Default.Shield,
        color = AlertRed,
        screen = Screen.Settings
    )
)
