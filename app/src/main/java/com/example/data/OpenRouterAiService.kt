package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object OpenRouterAiService : AiService {
    private const val TAG = "OpenRouterAiService"
    private const val OPEN_ROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
    private const val MODEL_NAME = "gpt-4o-mini"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun callOpenRouter(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.OPENROUTER_API_KEY
        if (apiKey.isBlank() || apiKey == "YOUR_OPENROUTER_API_KEY") {
            Log.e(TAG, "OpenRouter API key is missing or placeholder")
            throw IllegalStateException("OpenRouter API key is not configured. Add OPENROUTER_API_KEY to your .env or local properties.")
        }

        val messages = JSONArray().apply {
            systemInstruction?.let {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", it)
                })
            }
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }

        val requestJson = JSONObject().apply {
            put("model", MODEL_NAME)
            put("messages", messages)
            put("temperature", 0.7)
            put("max_tokens", 800)
        }

        val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(OPEN_ROUTER_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .post(body)
            .build()

        client.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = "OpenRouter API error ${response.code}: ${response.message}. Body: $responseBody"
                Log.e(TAG, message)
                throw IllegalStateException(message)
            }
            if (responseBody.isBlank()) {
                throw IllegalStateException("OpenRouter returned empty response")
            }
            val json = JSONObject(responseBody)
            val choices = json.optJSONArray("choices") ?: JSONArray()
            if (choices.length() == 0) {
                throw IllegalStateException("OpenRouter returned no choices")
            }
            val firstChoice = choices.getJSONObject(0)
            val message = firstChoice.optJSONObject("message")
            val content = message?.optString("content") ?: firstChoice.optString("text")
            return@withContext content ?: ""
        }
    }

    override suspend fun analyzeJobOffer(input: JobOfferInput): ScamReport {
        val prompt = buildString {
            append("Analyze the following job offer for potential scam risk and output valid JSON only with the keys: score, riskLevel, redFlags, missingInformation, recommendation, disclaimer, recruiterQuestions, explanation. Use arrays for redFlags, missingInformation, and recruiterQuestions.\n\n")
            append("Job title: ${input.jobTitle}\n")
            append("Company name: ${input.companyName}\n")
            append("Country: ${input.country}\n")
            append("Salary: ${input.salary}\n")
            append("Contact method: ${input.contactMethod}\n")
            append("Job description: ${input.jobDescription}\n")
            append("Job link: ${input.jobLink}\n")
            append("Requires money upfront: ${input.isMoneyUpfront}\n")
            append("Contract provided: ${input.isContractProvided}\n")
            append("Company website available: ${input.isCompanyWebsiteAvailable}\n")
            append("Pressure to pay quickly: ${input.isPressureToPayQuickly}\n")
            append("Recruiter license number: ${input.recruiterLicenseNumber}\n")
            append("Respond with JSON only and do not include any extra explanation outside JSON.")
        }

        val systemInstruction = "You are an expert scam analyst for international job offers targeted at Asian workers seeking European visa sponsorship."
        val response = callOpenRouter(prompt, systemInstruction)

        return try {
            parseScamReportFromJson(response)
        } catch (exception: Exception) {
            Log.e(TAG, "Failed to parse OpenRouter job offer AI response", exception)
            throw exception
        }
    }

    override suspend fun analyzeCv(cvText: String): CvAnalysisReport {
        val prompt = buildString {
            append("Analyze the following CV/resume text for European ATS and give output as valid JSON only with keys: atsScore, weaknesses, missingSkills, improvedSummary, suggestedJobTitles, bestTargetCountries, improvedBulletPoints.\n\n")
            append(cvText.trim())
            append("\n\nRespond only with JSON. Do not include any extra explanation outside the JSON object.")
        }
        val systemInstruction = "You are a professional CV analyst creating high-quality European resume feedback for international job seekers."
        val response = callOpenRouter(prompt, systemInstruction)
        return try {
            parseCvAnalysisReportFromJson(response)
        } catch (exception: Exception) {
            Log.e(TAG, "Failed to parse OpenRouter CV AI response", exception)
            throw exception
        }
    }

    private fun parseScamReportFromJson(response: String): ScamReport {
        val json = JSONObject(response)
        val score = json.optInt("score", 0)
        val riskLevel = json.optString("riskLevel", "Suspicious")
        val redFlags = json.optJSONArray("redFlags")?.toStringList() ?: emptyList()
        val missingInformation = json.optJSONArray("missingInformation")?.toStringList() ?: emptyList()
        val recommendation = json.optString("recommendation", "Review the offer carefully and verify all details before paying.")
        val disclaimer = json.optString("disclaimer", "Use this analysis as a guide only.")
        val recruiterQuestions = json.optJSONArray("recruiterQuestions")?.toStringList() ?: emptyList()
        val explanation = json.optString("explanation", "")
        return ScamReport(
            score = score.coerceIn(0, 100),
            riskLevel = riskLevel.ifBlank { "Suspicious" },
            redFlags = redFlags,
            missingInformation = missingInformation,
            recommendation = recommendation,
            disclaimer = disclaimer,
            aiRecruiterQuestions = recruiterQuestions,
            aiExplanation = explanation,
            isAiEnhanced = true
        )
    }

    private fun parseCvAnalysisReportFromJson(response: String): CvAnalysisReport {
        val json = JSONObject(response)
        val atsScore = json.optInt("atsScore", 50).coerceIn(0, 100)
        val weaknesses = json.optJSONArray("weaknesses")?.toStringList() ?: emptyList()
        val missingSkills = json.optJSONArray("missingSkills")?.toStringList() ?: emptyList()
        val improvedSummary = json.optString("improvedSummary", "No summary suggested.")
        val suggestedJobTitles = json.optJSONArray("suggestedJobTitles")?.toStringList() ?: emptyList()
        val bestTargetCountries = json.optJSONArray("bestTargetCountries")?.toStringList() ?: emptyList()
        val improvedBulletPoints = json.optJSONArray("improvedBulletPoints")?.toStringList() ?: emptyList()
        return CvAnalysisReport(
            atsScore = atsScore,
            weaknesses = weaknesses,
            missingSkills = missingSkills,
            improvedSummary = improvedSummary,
            suggestedJobTitles = suggestedJobTitles,
            bestTargetCountries = bestTargetCountries,
            improvedBulletPoints = improvedBulletPoints
        )
    }

    private fun JSONArray.toStringList(): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotBlank()) {
                list.add(value)
            }
        }
        return list
    }
}
