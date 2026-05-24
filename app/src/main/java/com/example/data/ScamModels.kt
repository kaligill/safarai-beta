package com.example.data

import kotlin.math.min
import org.json.JSONArray

// Input model for a job offer to be scanned for scam risk.
data class JobOfferInput(
    val jobTitle: String = "",
    val companyName: String = "",
    val country: String = "",
    val salary: String = "",
    val contactMethod: String = "",
    val jobDescription: String = "",
    val jobLink: String = "",
    val isMoneyUpfront: Boolean? = null,
    val isContractProvided: Boolean? = null,
    val isCompanyWebsiteAvailable: Boolean? = null,
    val isPressureToPayQuickly: Boolean? = null,
    val recruiterLicenseNumber: String = ""
)

// Result model containing the scam score, risk level, detected flags and recommendations.
data class ScamReport(
    val score: Int,
    val riskLevel: String,
    val redFlags: List<String>,
    val missingInformation: List<String>,
    val recommendation: String,
    val disclaimer: String,
    val aiRecruiterQuestions: List<String> = emptyList(),
    val aiExplanation: String = "",
    val isAiEnhanced: Boolean = false
)

fun JobOfferInput.evaluateScamRisk(): ScamReport {
    var score = 0
    val redFlags = mutableListOf<String>()
    val missingFields = mutableListOf<String>()

    if (isMoneyUpfront == true) {
        score += 30
        redFlags += "Asks for money upfront"
    }

    val contactLower = contactMethod.trim().lowercase()
    val hasWhatsAppOnly = contactLower.contains("whatsapp") &&
            !contactLower.contains("email") &&
            !contactLower.contains("phone")
    if (hasWhatsAppOnly) {
        score += 15
        redFlags += "WhatsApp-only contact method"
    }

    val normalizedSalary = parseSalaryValue(salary)
    val salaryIsUnrealistic = normalizedSalary != null &&
            (normalizedSalary >= 120_000 ||
                    (salary.contains("month", ignoreCase = true) && normalizedSalary >= 10_000) ||
                    (salary.contains("year", ignoreCase = true) && normalizedSalary >= 120_000))
    if (salaryIsUnrealistic) {
        score += 20
        redFlags += "Salary appears unrealistic for the role"
    }

    if (isCompanyWebsiteAvailable == false) {
        score += 15
        redFlags += "No company website available"
    }

    if (isContractProvided == false) {
        score += 20
        redFlags += "No written contract provided"
    }

    if (isPressureToPayQuickly == true) {
        score += 20
        redFlags += "Pressure to pay quickly"
    }

    val detailsLower = jobDescription.trim().lowercase()
    val vagueTriggerWords = listOf("apply now", "urgent", "asap", "limited time", "quickly", "instant", "immediately", "exclusive opportunity")
    val isVagueDetails = jobDescription.trim().length < 100 || vagueTriggerWords.any { detailsLower.contains(it) }
    if (isVagueDetails) {
        score += 10
        redFlags += "Job description is vague or lacks clear details"
    }

    if (recruiterLicenseNumber.isBlank()) {
        score += 15
        redFlags += "No recruiter license or registration number provided"
    }

    if (jobTitle.isBlank()) missingFields += "Job title"
    if (companyName.isBlank()) missingFields += "Company name"
    if (country.isBlank()) missingFields += "Country"
    if (salary.isBlank()) missingFields += "Salary"
    if (contactMethod.isBlank()) missingFields += "Contact method"
    if (jobDescription.isBlank()) missingFields += "Job description"
    if (jobLink.isBlank()) missingFields += "Job link"
    if (isMoneyUpfront == null) missingFields += "Upfront money answer"
    if (isContractProvided == null) missingFields += "Contract answer"
    if (isCompanyWebsiteAvailable == null) missingFields += "Company website availability answer"
    if (isPressureToPayQuickly == null) missingFields += "Pressure to pay quickly answer"
    if (recruiterLicenseNumber.isBlank()) missingFields += "Recruiter license number"

    val clampedScore = min(score, 100)
    val riskLevel = when (clampedScore) {
        in 0..30 -> "Safe"
        in 31..60 -> "Suspicious"
        else -> "High Risk"
    }

    val recommendation = when (riskLevel) {
        "Safe" -> "The job offer seems low risk, but always verify the employer and never send money before official authorization."
        "Suspicious" -> "This offer has red flags. Confirm the company name, website, and contract terms before taking further action. Avoid paying money until you verify."
        else -> "High risk detected. Do not pay any fees and verify this offer through official company or government channels before proceeding."
    }

    val disclaimer = "This tool is a rule-based scam detector and not a substitute for official verification. If in doubt, consult local authorities or your embassy."

    return ScamReport(
        score = clampedScore,
        riskLevel = riskLevel,
        redFlags = redFlags.distinct(),
        missingInformation = missingFields,
        recommendation = recommendation,
        disclaimer = disclaimer
    )
}

fun ScamReport.toVerificationReport(input: JobOfferInput): VerificationReport {
    return VerificationReport(
        queryText = "",
        analysisResult = "",
        riskRating = riskLevel,
        jobTitle = input.jobTitle,
        companyName = input.companyName,
        country = input.country,
        salary = input.salary,
        contactMethod = input.contactMethod,
        jobDescription = input.jobDescription,
        jobLink = input.jobLink,
        isMoneyUpfront = input.isMoneyUpfront,
        isContractProvided = input.isContractProvided,
        isCompanyWebsiteAvailable = input.isCompanyWebsiteAvailable,
        isPressureToPayQuickly = input.isPressureToPayQuickly,
        recruiterLicenseNumber = input.recruiterLicenseNumber,
        score = score,
        redFlagsJson = JSONArray(redFlags).toString(),
        recommendation = recommendation,
        createdDate = System.currentTimeMillis()
    )
}

fun ScamReport.mergeWithAi(aiReport: ScamReport): ScamReport {
    return copy(
        score = maxOf(score, aiReport.score),
        riskLevel = aiReport.riskLevel.ifBlank { riskLevel },
        redFlags = (redFlags + aiReport.redFlags).distinct(),
        missingInformation = (missingInformation + aiReport.missingInformation).distinct(),
        recommendation = aiReport.recommendation.ifBlank { recommendation },
        disclaimer = disclaimer,
        aiRecruiterQuestions = aiReport.aiRecruiterQuestions,
        aiExplanation = aiReport.aiExplanation,
        isAiEnhanced = aiReport.isAiEnhanced || isAiEnhanced
    )
}

private fun parseSalaryValue(salaryText: String): Int? {
    if (salaryText.isBlank()) return null
    val digits = Regex("\\d+[\\d.,]*").findAll(salaryText)
        .map { it.value }
        .toList()
    if (digits.isEmpty()) return null
    val numberText = digits.first().replace("", "").replace(",", "").replace(" ", "")
    val numeric = numberText.toDoubleOrNull()?.toInt() ?: return null
    return when {
        salaryText.contains("month", ignoreCase = true) -> numeric * 12
        salaryText.contains("week", ignoreCase = true) -> numeric * 52
        salaryText.contains("day", ignoreCase = true) -> numeric * 260
        else -> numeric
    }
}
