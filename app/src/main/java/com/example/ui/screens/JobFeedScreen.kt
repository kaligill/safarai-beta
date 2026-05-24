package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verify
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.navigation.Screen
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ContentGray
import com.example.ui.theme.IceBlue
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WarmMediumGray
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class JobListing(
    val id: Int,
    val title: String,
    val company: String,
    val country: String,
    val salary: String,
    val visaSponsorship: String,
    val verified: Boolean,
    val applyLink: String
)

private val demoJobListings = listOf(
    JobListing(
        id = 1,
        title = "Customer Support Specialist",
        company = "Nordic Health Partners",
        country = "Germany",
        salary = "€45,000 - €52,000",
        visaSponsorship = "Yes",
        verified = true,
        applyLink = "https://example.com/apply/customer-support"
    ),
    JobListing(
        id = 2,
        title = "Logistics Coordinator",
        company = "GlobalCare Relocation",
        country = "Netherlands",
        salary = "€40,000 - €48,000",
        visaSponsorship = "Unknown",
        verified = false,
        applyLink = "https://example.com/apply/logistics-coordinator"
    ),
    JobListing(
        id = 3,
        title = "Hospital Administration Assistant",
        company = "ClearPath Medical",
        country = "Canada",
        salary = "CAD 55,000 - 63,000",
        visaSponsorship = "No",
        verified = true,
        applyLink = "https://example.com/apply/admin-assistant"
    ),
    JobListing(
        id = 4,
        title = "IT Support Technician",
        company = "EuroTech Staffing",
        country = "Ireland",
        salary = "€38,000 - €44,000",
        visaSponsorship = "Yes",
        verified = false,
        applyLink = "https://example.com/apply/it-support"
    )
)

private sealed interface JobFeedUiState {
    object Loading : JobFeedUiState
    object Empty : JobFeedUiState
    data class Success(val jobs: List<JobListing>) : JobFeedUiState
    data class Error(val message: String) : JobFeedUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobFeedScreen(
    onNavigate: (Screen) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val savedJobs = remember { mutableStateMapOf<Int, Boolean>() }
    var uiState by remember { mutableStateOf<JobFeedUiState>(JobFeedUiState.Loading) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(450)
        uiState = if (demoJobListings.isEmpty()) {
            JobFeedUiState.Empty
        } else {
            JobFeedUiState.Success(demoJobListings)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        HeaderSection(onNavigate)

        when (val state = uiState) {
            is JobFeedUiState.Loading -> LoadingState()
            is JobFeedUiState.Empty -> EmptyState(onRetry = {
                uiState = JobFeedUiState.Loading
                coroutineScope.launch {
                    delay(400)
                    uiState = JobFeedUiState.Success(demoJobListings)
                }
            })
            is JobFeedUiState.Error -> ErrorState(state.message, onRetry = {
                uiState = JobFeedUiState.Loading
                coroutineScope.launch {
                    delay(400)
                    uiState = JobFeedUiState.Success(demoJobListings)
                }
            })
            is JobFeedUiState.Success -> JobList(
                jobs = state.jobs,
                savedJobs = savedJobs,
                onSaveToggle = { id -> savedJobs[id] = savedJobs[id] != true },
                onApply = { uriHandler.openUri(it) }
            )
        }
    }
}

@Composable
private fun HeaderSection(onNavigate: (Screen) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Visa Sponsor Jobs",
                    color = OffWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Demo feed with verified and risk-aware listings.",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Work,
                contentDescription = null,
                tint = IceBlue,
                modifier = Modifier.size(40.dp)
            )
        }

        PremiumBanner(onNavigate = onNavigate)
    }
}

@Composable
private fun PremiumBanner(onNavigate: (Screen) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, WarningGold.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigate(Screen.Settings) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(text = "Unlock premium sponsor tools", color = OffWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Full CV rewrite, auto apply assistant, and priority alerts coming soon.", color = ContentGray, fontSize = 12.sp)
            }
            Text(
                text = "Locked",
                color = WarningGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .border(BorderStroke(1.dp, WarningGold), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(color = IceBlue)
        Text(text = "Loading demo jobs...", color = ContentGray)
    }
}

@Composable
private fun EmptyState(onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = Icons.Default.WarningAmber, contentDescription = null, tint = WarningGold, modifier = Modifier.size(36.dp))
            Text(text = "No demo jobs available.", color = OffWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Try refreshing or check back later for more verified sponsor listings.", color = ContentGray, textAlign = TextAlign.Center)
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = IceBlue)) {
                Text(text = "Refresh", color = OffWhite)
            }
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
            Text(text = "Unable to load jobs", color = OffWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = message, color = ContentGray, textAlign = TextAlign.Center)
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = IceBlue)) {
                Text(text = "Try again", color = OffWhite)
            }
        }
    }
}

@Composable
private fun JobList(
    jobs: List<JobListing>,
    savedJobs: MutableMap<Int, Boolean>,
    onSaveToggle: (Int) -> Unit,
    onApply: (String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(jobs) { job ->
            JobCard(
                job = job,
                isSaved = savedJobs[job.id] == true,
                onToggleSave = { onSaveToggle(job.id) },
                onApply = { onApply(job.applyLink) }
            )
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { /* no-op */ },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmMediumGray)
            ) {
                Text("Show more jobs soon", color = ContentGray)
            }
        }
    }
}

@Composable
private fun JobCard(
    job: JobListing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onApply: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, color = OffWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(job.company, color = ContentGray, fontSize = 13.sp)
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "Saved" else "Save",
                        tint = if (isSaved) SageGreen else ContentGray
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabelChip(icon = Icons.Default.LocationOn, label = job.country)
                LabelChip(icon = Icons.Default.MonetizationOn, label = job.salary)
                LabelChip(icon = Icons.Default.Domain, label = "Visa: ${job.visaSponsorship}")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerifiedBadge(verified = job.verified)
                RiskBadge(verified = job.verified, visaSponsorship = job.visaSponsorship)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apply now",
                    color = IceBlue,
                    style = TextStyle(textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Medium),
                    modifier = Modifier.clickable(onClick = onApply)
                )
                Text(
                    text = if (job.verified) "Trusted" else "Check details",
                    color = if (job.verified) SageGreen else WarningGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LabelChip(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = WarmMediumGray.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = ContentGray, modifier = Modifier.size(16.dp))
            Text(text = label, color = OffWhite, fontSize = 12.sp)
        }
    }
}

@Composable
private fun VerifiedBadge(verified: Boolean) {
    val background = if (verified) SageGreen.copy(alpha = 0.18f) else WarningGold.copy(alpha = 0.18f)
    val textColor = if (verified) SageGreen else WarningGold
    val label = if (verified) "Verified sponsor" else "Unverified"

    Surface(shape = RoundedCornerShape(12.dp), color = background) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = Icons.Default.Verify, contentDescription = null, tint = textColor, modifier = Modifier.size(16.dp))
            Text(text = label, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RiskBadge(verified: Boolean, visaSponsorship: String) {
    val label = when {
        verified -> "Low risk"
        visaSponsorship == "Unknown" -> "Review sponsor"
        else -> "Moderate risk"
    }
    val badgeColor = when {
        verified -> SageGreen
        visaSponsorship == "Unknown" -> WarningGold
        else -> WarningGold
    }
    val icon = if (verified) Icons.Default.Verify else Icons.Default.WarningAmber

    Surface(shape = RoundedCornerShape(12.dp), color = badgeColor.copy(alpha = 0.16f)) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(16.dp))
            Text(text = label, color = badgeColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
