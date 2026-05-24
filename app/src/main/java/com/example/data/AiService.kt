package com.example.data

interface AiService {
    suspend fun analyzeJobOffer(input: JobOfferInput): ScamReport
    suspend fun analyzeCv(cvText: String): CvAnalysisReport
}
