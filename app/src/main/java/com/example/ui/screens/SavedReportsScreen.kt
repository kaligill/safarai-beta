package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VerificationReport
import com.example.navigation.Screen
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ContentGray
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MaterialTheme
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WarmMediumGray
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedReportsScreen(
    reports: List<VerificationReport> = emptyList(),
    onDeleteReport: (Int) -> Unit = {},
    onNavigate: (Screen) -> Unit
) {
    var selectedReport by remember { mutableStateOf<VerificationReport?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Saved Scam Reports",
                    color = OffWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Review and manage saved job offer checks.",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = "Saved Reports",
                tint = IceBlue,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No saved reports yet.",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reports) { report ->
                    val riskColor = when (report.riskRating) {
                        "High Risk" -> AlertRed
                        "Suspicious" -> WarningGold
                        else -> SageGreen
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                        border = BorderStroke(1.dp, riskColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReport = report }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(report.jobTitle.ifBlank { "Saved scam report" }, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(report.companyName.ifBlank { report.queryText.takeIf { it.isNotEmpty() } ?: "Unknown source" }, color = ContentGray, fontSize = 12.sp)
                                }
                                IconButton(onClick = { onDeleteReport(report.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete report", tint = AlertRed)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${report.riskRating} • ${formatReportDate(report.createdDate)}",
                                color = riskColor,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        selectedReport?.let { report ->
            DetailCard(report = report)
            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = { onNavigate(Screen.Home) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IceBlue)
        ) {
            Text("Back to Home", color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun DetailCard(report: VerificationReport) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Report details", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(10.dp))
            ReportRow("Job title", report.jobTitle)
            ReportRow("Company", report.companyName)
            ReportRow("Country", report.country)
            ReportRow("Salary", report.salary)
            ReportRow("Contact method", report.contactMethod)
            ReportRow("Risk", report.riskRating)
            ReportRow("Score", report.score.toString())
            ReportRow("Created", formatReportDate(report.createdDate))
            Spacer(modifier = Modifier.height(10.dp))
            Text("Recommendation", color = OffWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(report.recommendation, color = ContentGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Red flags", color = OffWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            parseRedFlags(report.redFlagsJson).forEach { flag ->
                Text("• $flag", color = ContentGray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    if (value.isBlank()) return
    Column(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(label, color = ContentGray, fontSize = 11.sp)
        Text(value, color = OffWhite, fontSize = 13.sp)
    }
}

private fun formatReportDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}

private fun parseRedFlags(raw: String): List<String> {
    return try {
        JSONArray(raw).let { json ->
            List(json.length()) { index -> json.optString(index) }
        }
    } catch (_: Exception) {
        raw.split("||").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
