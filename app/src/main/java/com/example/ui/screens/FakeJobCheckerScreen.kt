package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.data.JobOfferInput
import com.example.data.OpenRouterAiService
import com.example.data.ScamReport
import com.example.data.VerificationReport
import com.example.data.evaluateScamRisk
import com.example.data.toVerificationReport
import com.example.data.mergeWithAi
import com.example.navigation.Screen
import com.example.ui.theme.ContentGray
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MaterialTheme
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SageGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WarmMediumGray
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Work

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FakeJobCheckerScreen(
    onNavigate: (Screen) -> Unit,
    onSaveReport: (VerificationReport) -> Unit = {}
) {
    var input by remember { mutableStateOf(JobOfferInput()) }
    var report by remember { mutableStateOf<ScamReport?>(null) }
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
                    text = "Fake Job Checker",
                    color = OffWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Rule-based job offer scam detection",
                    color = ContentGray,
                    fontSize = 14.sp
                )
            }
            Icon(
                imageVector = Icons.Default.Work,
                contentDescription = "Fake Job Checker",
                tint = IceBlue,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        FormTextField(
            label = "Job title",
            value = input.jobTitle,
            onValueChange = { input = input.copy(jobTitle = it) }
        )

        FormTextField(
            label = "Company name",
            value = input.companyName,
            onValueChange = { input = input.copy(companyName = it) }
        )

        FormTextField(
            label = "Country",
            value = input.country,
            onValueChange = { input = input.copy(country = it) }
        )

        FormTextField(
            label = "Salary",
            value = input.salary,
            onValueChange = { input = input.copy(salary = it) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            placeholder = "e.g. 3000 EUR/month, $18,000/year"
        )

        FormTextField(
            label = "Contact method",
            value = input.contactMethod,
            onValueChange = { input = input.copy(contactMethod = it) },
            placeholder = "e.g. WhatsApp, Email, Phone"
        )

        FormTextField(
            label = "Job description",
            value = input.jobDescription,
            onValueChange = { input = input.copy(jobDescription = it) },
            singleLine = false,
            modifier = Modifier.height(120.dp)
        )

        FormTextField(
            label = "Job link",
            value = input.jobLink,
            onValueChange = { input = input.copy(jobLink = it) },
            placeholder = "e.g. https://company.example/careers"
        )

        Spacer(modifier = Modifier.height(12.dp))

        YesNoField(
            label = "Does agent ask money upfront?",
            value = input.isMoneyUpfront,
            onSelect = { input = input.copy(isMoneyUpfront = it) }
        )

        YesNoField(
            label = "Is contract provided?",
            value = input.isContractProvided,
            onSelect = { input = input.copy(isContractProvided = it) }
        )

        YesNoField(
            label = "Is company website available?",
            value = input.isCompanyWebsiteAvailable,
            onSelect = { input = input.copy(isCompanyWebsiteAvailable = it) }
        )

        YesNoField(
            label = "Is there pressure to pay quickly?",
            value = input.isPressureToPayQuickly,
            onSelect = { input = input.copy(isPressureToPayQuickly = it) }
        )

        FormTextField(
            label = "Recruiter license number",
            value = input.recruiterLicenseNumber,
            onValueChange = { input = input.copy(recruiterLicenseNumber = it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                aiError = null
                report = input.evaluateScamRisk()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IceBlue)
        ) {
            Text("Analyze job offer", color = OffWhite, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        report?.let { result ->
            ScamResultCard(report = result)

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    aiError = null
                    isAiAnalyzing = true
                    val ruleReport = result
                    coroutineScope.launch {
                        try {
                            val aiReport = OpenRouterAiService.analyzeJobOffer(input)
                            report = ruleReport.mergeWithAi(aiReport)
                        } catch (e: Exception) {
                            aiError = e.message ?: "AI analysis failed. Showing rule-based result."
                            report = ruleReport
                        } finally {
                            isAiAnalyzing = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarningGold),
                enabled = !isAiAnalyzing
            ) {
                Text(
                    if (isAiAnalyzing) "Analyzing with AI..." else "Enhance with AI",
                    color = OffWhite,
                    fontWeight = FontWeight.Bold
                )
            }

            aiError?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(message, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onSaveReport(result.toVerificationReport(input)) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
            ) {
                Text("Save report", color = OffWhite, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onNavigate(Screen.Home) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarmMediumGray)
        ) {
            Text("Back to Home", color = ContentGray)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = ContentGray) },
        placeholder = { Text(placeholder, color = ContentGray) },
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        textStyle = TextStyle(color = OffWhite),
        singleLine = singleLine,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IceBlue,
            unfocusedBorderColor = WarmMediumGray,
            focusedLabelColor = IceBlue,
            cursorColor = OffWhite,
            containerColor = WarmMediumGray
        )
    )
}

@Composable
private fun YesNoField(
    label: String,
    value: Boolean?,
    onSelect: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(label, color = OffWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectionButton(
                text = "Yes",
                selected = value == true,
                onClick = { onSelect(true) }
            )
            SelectionButton(
                text = "No",
                selected = value == false,
                onClick = { onSelect(false) }
            )
        }
    }
}

@Composable
private fun SelectionButton(text: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, if (selected) IceBlue else ContentGray.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) IceBlue.copy(alpha = 0.2f) else WarmMediumGray,
            contentColor = if (selected) OffWhite else ContentGray
        ),
        modifier = Modifier.weight(1f)
    ) {
        Text(text, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun ScamResultCard(report: ScamReport) {
    val riskColor = when (report.riskLevel) {
        "High Risk" -> MaterialTheme.colorScheme.error
        "Suspicious" -> WarningGold
        else -> SageGreen
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        border = BorderStroke(1.dp, riskColor.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("Scam Risk Score", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Score: ${report.score}", color = OffWhite, fontSize = 14.sp)
                Text(report.riskLevel, color = riskColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Red flags:", color = riskColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            if (report.redFlags.isEmpty()) {
                Text("No major red flags detected.", color = OffWhite, fontSize = 12.sp)
            } else {
                report.redFlags.forEach { flag ->
                    Text("• $flag", color = OffWhite, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Missing information:", color = ContentGray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            if (report.missingInformation.isEmpty()) {
                Text("All required fields completed.", color = OffWhite, fontSize = 12.sp)
            } else {
                report.missingInformation.forEach { missing ->
                    Text("• $missing", color = OffWhite, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Recommendation:", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(report.recommendation, color = OffWhite, fontSize = 12.sp, lineHeight = 17.sp)

            Spacer(modifier = Modifier.height(14.dp))
            if (report.aiExplanation.isNotBlank()) {
                Text("AI Explanation:", color = IceBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(report.aiExplanation, color = OffWhite, fontSize = 12.sp, lineHeight = 17.sp)
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (report.aiRecruiterQuestions.isNotEmpty()) {
                Text("Recruiter questions to ask:", color = IceBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                report.aiRecruiterQuestions.forEach { question ->
                    Text("• $question", color = OffWhite, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Text("Disclaimer:", color = ContentGray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(report.disclaimer, color = ContentGray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
