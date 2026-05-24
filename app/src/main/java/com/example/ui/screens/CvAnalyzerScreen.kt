package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CvAnalysisReport
import com.example.data.OpenRouterAiService
import com.example.navigation.Screen
import com.example.ui.theme.ContentGray
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MaterialTheme
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WarmMediumGray
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Score
import androidx.compose.material.icons.filled.Sparkle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CvAnalyzerScreen(
    onNavigate: (Screen) -> Unit
) {
    var cvText by remember { mutableStateOf("") }
    var analysis by remember { mutableStateOf<CvAnalysisReport?>(null) }
    var isAiAnalyzing by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CV Analyzer",
                    color = OffWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Paste your CV text and get instant AI-enhanced feedback with rule-based fallback.",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "CV Analyzer",
                tint = IceBlue,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cvText,
            onValueChange = { cvText = it },
            label = { Text("Paste CV text", color = ContentGray) },
            placeholder = { Text("Enter CV or resume summary here...", color = ContentGray) },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(bottom = 16.dp),
            textStyle = TextStyle(color = OffWhite),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = IceBlue,
                unfocusedBorderColor = WarmMediumGray,
                focusedLabelColor = IceBlue,
                cursorColor = OffWhite,
                containerColor = WarmMediumGray
            )
        )

        Button(
            onClick = {
                aiError = null
                isAiAnalyzing = true
                coroutineScope.launch {
                    try {
                        analysis = OpenRouterAiService.analyzeCv(cvText)
                    } catch (e: Exception) {
                        aiError = e.message ?: "AI failed. Showing rule-based result."
                        analysis = analyzeCvText(cvText)
                    } finally {
                        isAiAnalyzing = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IceBlue),
            enabled = !isAiAnalyzing
        ) {
            Text(
                if (isAiAnalyzing) "Analyzing with AI..." else "Analyze CV",
                color = OffWhite,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        aiError?.let { errorMessage ->
            Text(errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(10.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))

        analysis?.let { result ->
            ResultCard(title = "ATS Score", icon = Icons.Default.Score) {
                Text("${result.atsScore}%", color = OffWhite, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Weak points", icon = Icons.Default.Lightbulb) {
                result.weaknesses.forEach { point ->
                    Text("• $point", color = OffWhite, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Missing skills", icon = Icons.Default.Sparkle) {
                if (result.missingSkills.isEmpty()) {
                    Text("No major missing skills detected.", color = OffWhite, fontSize = 13.sp)
                } else {
                    result.missingSkills.forEach { skill ->
                        Text("• $skill", color = OffWhite, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Improved summary", icon = Icons.Default.Description) {
                Text(result.improvedSummary, color = ContentGray, fontSize = 13.sp, lineHeight = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Suggested job titles", icon = Icons.Default.Score) {
                result.suggestedJobTitles.forEach { title ->
                    Text("• $title", color = OffWhite, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Best target countries", icon = Icons.Default.Lightbulb) {
                result.bestTargetCountries.forEach { country ->
                    Text("• $country", color = OffWhite, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ResultCard(title = "Improved bullets", icon = Icons.Default.Sparkle) {
                result.improvedBulletPoints.forEach { bullet ->
                    Text("• $bullet", color = OffWhite, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onNavigate(Screen.Home) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarmMediumGray)
        ) {
            Text("Back to Home", color = ContentGray)
        }
    }
}

@Composable
private fun ResultCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = IceBlue)
                Text(title, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

private fun analyzeCvText(text: String): CvAnalysisReport {
    val cleaned = text.trim()
    if (cleaned.isEmpty()) {
        return CvAnalysisReport(
            atsScore = 0,
            weaknesses = listOf("No CV text provided."),
            missingSkills = listOf("Clear work history", "Relevant skills", "Action-oriented achievements"),
            improvedSummary = "Please paste your CV text above to receive feedback.",
            suggestedJobTitles = listOf("General Operations Associate", "Customer Support Specialist", "Administrative Assistant"),
            bestTargetCountries = listOf("Germany", "Netherlands", "Canada"),
            improvedBulletPoints = listOf("Start with a clear professional summary.", "Add measurable accomplishments for each role.", "Use strong action verbs and keywords.")
        )
    }

    val words = cleaned.split("\\s+".toRegex()).filter { it.isNotBlank() }
    val skillPatterns = mapOf(
        "Project management" to listOf("project", "scrum", "kanban", "pm"),
        "Communication" to listOf("communication", "present", "stakeholder", "collaborat", "liaison"),
        "Data analysis" to listOf("analysis", "analytics", "data", "insight", "report"),
        "SQL" to listOf("sql", "database", "db", "postgres", "mysql"),
        "Excel" to listOf("excel", "spreadsheet", "pivot", "vlook"),
        "Cloud computing" to listOf("cloud", "aws", "azure", "gcp", "serverless"),
        "Team leadership" to listOf("lead", "managed", "supervised", "coached", "mentored"),
        "Customer service" to listOf("customer", "client", "support", "helpdesk", "service")
    )

    val presentSkills = skillPatterns.filter { (_, tokens) -> tokens.any { cleaned.contains(it, ignoreCase = true) } }.keys.toList()
    val missingSkills = skillPatterns.keys.filter { it !in presentSkills }.take(5)

    val scoreBase = 30 + minOf(words.size / 15, 30) + minOf(presentSkills.size * 6, 30)
    val atsScore = scoreBase.coerceAtMost(95)

    val weaknesses = mutableListOf<String>()
    if (words.size < 150) weaknesses += "CV appears short and may lack detail."
    if (words.size > 600) weaknesses += "CV is long and may lose recruiter focus."
    if (!cleaned.contains("achieved", ignoreCase = true) && !cleaned.contains("improved", ignoreCase = true)) weaknesses += "Few measurable achievements are described."
    if (!cleaned.contains("managed", ignoreCase = true) && !cleaned.contains("led", ignoreCase = true) && !cleaned.contains("delivered", ignoreCase = true)) weaknesses += "More leadership and delivery verbs would strengthen this CV."
    if (presentSkills.isEmpty()) weaknesses += "Not enough clear skills keywords for an ATS-friendly CV."
    if (weaknesses.isEmpty()) weaknesses += "CV has a solid base but can still be improved with clearer metrics."

    val suggestedJobTitles = buildList {
        when {
            cleaned.contains("software", ignoreCase = true) || cleaned.contains("developer", ignoreCase = true) || cleaned.contains("java", ignoreCase = true) || cleaned.contains("kotlin", ignoreCase = true) ->
                addAll(listOf("Software Engineer", "Backend Developer", "Full Stack Developer"))
            cleaned.contains("marketing", ignoreCase = true) || cleaned.contains("brand", ignoreCase = true) || cleaned.contains("campaign", ignoreCase = true) ->
                addAll(listOf("Marketing Specialist", "Digital Campaign Coordinator", "Brand Communications Associate"))
            cleaned.contains("analysis", ignoreCase = true) || cleaned.contains("data", ignoreCase = true) || cleaned.contains("report", ignoreCase = true) ->
                addAll(listOf("Business Analyst", "Data Analyst", "Operations Analyst"))
            cleaned.contains("customer", ignoreCase = true) || cleaned.contains("support", ignoreCase = true) ->
                addAll(listOf("Customer Success Representative", "Client Support Specialist", "Service Coordinator"))
            else ->
                addAll(listOf("Operations Specialist", "Administrative Coordinator", "Project Assistant"))
        }
    }

    val bestTargetCountries = when {
        cleaned.contains("europe", ignoreCase = true) || cleaned.contains("germany", ignoreCase = true) -> listOf("Germany", "Netherlands", "Sweden")
        cleaned.contains("canada", ignoreCase = true) -> listOf("Canada", "Australia", "United Kingdom")
        else -> listOf("Germany", "Canada", "Netherlands")
    }

    val summaryIntro = when {
        cleaned.contains("software", ignoreCase = true) || cleaned.contains("develop", ignoreCase = true) ->
            "Experienced software professional with a strong track record in building scalable applications and solving technical challenges."
        cleaned.contains("marketing", ignoreCase = true) ->
            "Results-oriented marketing professional with experience delivering campaigns that drive growth and engagement."
        cleaned.contains("analysis", ignoreCase = true) ->
            "Analytical specialist skilled at turning data into actionable insight and optimized business outcomes."
        else ->
            "Organized professional with experience delivering reliable results across operations, team support, and process improvement."
    }

    val improvedSummary = buildString {
        append(summaryIntro)
        if (presentSkills.isNotEmpty()) {
            append(" Key strengths include ")
            append(presentSkills.take(3).joinToString(", "))
            append(".")
        }
    }

    val improvedBulletPoints = buildList {
        if (cleaned.contains("managed", ignoreCase = true) || cleaned.contains("led", ignoreCase = true)) {
            add("Led cross-functional teams to deliver projects on time and improve process efficiency.")
        } else {
            add("Use action verbs to describe contributions clearly, such as 'improved', 'delivered', or 'streamlined'.")
        }
        if (cleaned.contains("data", ignoreCase = true) || cleaned.contains("analysis", ignoreCase = true)) {
            add("Analyzed key performance metrics and generated reports that supported faster decision-making.")
        } else {
            add("Include at least one metric-driven result to make your impact measurable.")
        }
        if (cleaned.contains("customer", ignoreCase = true) || cleaned.contains("support", ignoreCase = true)) {
            add("Supported customers by resolving issues promptly and maintaining strong service quality.")
        } else {
            add("Highlight customer-facing or stakeholder collaboration experiences where possible.")
        }
    }

    return CvAnalysisReport(
        atsScore = atsScore,
        weaknesses = weaknesses,
        missingSkills = missingSkills,
        improvedSummary = improvedSummary,
        suggestedJobTitles = suggestedJobTitles.take(4),
        bestTargetCountries = bestTargetCountries,
        improvedBulletPoints = improvedBulletPoints
    )
}
