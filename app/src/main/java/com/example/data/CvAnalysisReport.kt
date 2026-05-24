package com.example.data

data class CvAnalysisReport(
    val atsScore: Int,
    val weaknesses: List<String>,
    val missingSkills: List<String>,
    val improvedSummary: String,
    val suggestedJobTitles: List<String>,
    val bestTargetCountries: List<String>,
    val improvedBulletPoints: List<String>
)
