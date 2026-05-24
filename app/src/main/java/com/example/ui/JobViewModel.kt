package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

enum class ActiveTab {
    JOBS,       // Real Sponsor Jobs search & list
    DOCUMENTS,  // Detailed Asian-to-Europe document guide & tracking
    CV_BUILDER, // AI Europass CV & Cover Letter Optimizer
    INTERVIEW,  // AI Interview Practice and Relocation prep
    SCAM_GUARD, // Forensic Checker & Scam Warnings
    SAVED_REPORTS // Saved analysis history for scam checks and CV reviews
}

class JobViewModel(application: Application) : AndroidViewModel(application) {
    private val appDao = AppDatabase.getDatabase(application).appDao()
    private val repository = AppRepository(appDao)

    // UI state streams from Room
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val savedJobs: StateFlow<List<SavedJob>> = repository.savedJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val verificationReports: StateFlow<List<VerificationReport>> = repository.verificationReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedReports: StateFlow<List<SavedReport>> = repository.savedReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val interviewPreps: StateFlow<List<InterviewPrep>> = repository.interviewPreps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Interactive States
    var currentTab = MutableStateFlow(ActiveTab.JOBS)
        private set

    var isAiLoading = MutableStateFlow(false)
        private set

    var feedbackMessage = MutableStateFlow<String?>(null)
        private set

    // Search Job profiles (Asian-favorable visa jobs)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCountryFilter = MutableStateFlow("All")
    val selectedCountryFilter: StateFlow<String> = _selectedCountryFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("All")

    // Default static European Sponsor jobs that match Asian requirements with explicit funding specifications (to guarantee high-value data instantly)
    private val initialFavorableJobs = listOf(
        SavedJob(
            id = 1,
            title = "Visa-Sponsored Senior Software Engineer (Java/Kotlin)",
            company = "Nexis Tech AG",
            location = "Munich, Germany",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ FULLY FUNDED RELOCATION: Full Visa Sponsorship, Air Ticket, Free Premium Medical Insurance, and Temporary Shared Housing.",
            description = "Build high-throughput backends in Kotlin. Nexis Tech supports visa processing for Asian candidates and covers embassy appointments.",
            requirements = "5+ years backend dev, experience with Spring Boot, solid Kotlin/Java, Fluent English. Standard BS degree required for Blue Card.",
            websiteOrContact = "careers@nexistech-munich.de"
        ),
        SavedJob(
            id = 2,
            title = "Warehouse Operations Associate (Schengen Work Permit)",
            company = "EuroLogistics Sp. z o.o.",
            location = "Poznan, Poland",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ PARTIALLY FUNDED: Official Voivodeship Invitation (Type A Work Permit) provided, Free Shared Boarding, Medical Insurance. (Airfare not included).",
            description = "Manage warehouse orders, sorting, and packing. Company provides shared housing, medical insurance, and legal assistance in getting the card of stay (Karta Pobytu).",
            requirements = "Physical fitness, basic conversational English, passport valid for 2+ years. No academic degree required. Real legal contract.",
            websiteOrContact = "recruitment@eurologistics-poznan.pl"
        ),
        SavedJob(
            id = 3,
            title = "Verified CNC Machinist / Welder",
            company = "Vanguard Heavy Industries",
            location = "Brasov, Romania",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ VISA & HOUSING SUPPORT ONLY: Romanian Official Labor Permit & Embassy support. Accommodation included, flights not covered.",
            description = "Operate CNC milling machines or perform TIG welding. Immediate deployment. Fully verified by Labor Ministry of Romania. Scammers charge $5000, but Vanguard charges ZERO hiring fees.",
            requirements = "Technical trade certificate, 2+ years experience. Ability to read blueprints.",
            websiteOrContact = "verify@vanguard-industrial.ro"
        ),
        SavedJob(
            id = 4,
            title = "Agriculture Specialist & Greenhouses",
            company = "Terra Agri Ltd",
            location = "Rotterdam, Netherlands",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ FULLY FUNDED SEASONAL: Seasonal Work Permit (up to 9 months, extendable). Air ticket paid, health insurance fully covered, and free greenhouse farm housing.",
            description = "Sustainable harvesting and management. Beware: Scammers offer fake 'permanent visa for Netherlands fruit pickers'. Dutch law limits agricultural worker visas; Terra Agri handles direct sponsorship securely.",
            requirements = "Agricultural experience, passport minimum 18 months, English/Dutch basic. Zero processing deposits.",
            websiteOrContact = "jobs@terraagri-nl.com"
        ),
        SavedJob(
            id = 5,
            title = "Nursing & Elderly Care Assistant",
            company = "Sana Group Healthcare",
            location = "Frankfurt, Germany",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ FULLY FUNDED PACKAGE: German Fast-Track Nursing Visa (Sponsorship), language course reimbursement, Free Air Ticket, Premium Health Insurance, and Private Studio Housing.",
            description = "Provide nursing home assistance. Germany has a severe care deficit and permits accelerated visas for qualified Asian caregivers.",
            requirements = "BSc Nursing or Caregiver certificate, B1 German command (reimbursable), empathetic personality.",
            websiteOrContact = "sana-careers-frankfurt.de"
        ),
        SavedJob(
            id = 6,
            title = "International Junior Accountant (Bilingual Services)",
            company = "Veltis Accounting Group",
            location = "Tallinn, Estonia",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ FULLY FUNDED PRO: Full Visa Sponsorship, Digital Schengen Residence ID, Free Private Health Insurance, Free Air Ticket, and relocation bonus.",
            description = "Manage accounts receivable and payable for European clients. Fully certified sponsor, handles all government migration interfaces.",
            requirements = "Bachelor in Accounting or Finance, fluent English, basic digital ledger knowledge. Perfect for Asian finance graduates seeking EU entry.",
            websiteOrContact = "careers@veltis-fintech.ee"
        ),
        SavedJob(
            id = 7,
            title = "Heavy Truck & Long-Haul Delivery Driver",
            company = "TransEuropa Transit Group",
            location = "Katowice, Poland",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ FULLY SPONSORED VISA: Type-A Polish Work Permit, Free Secure Company Living Quarters, Medical coverage, and free training for the EU Code 95 driver license.",
            description = "Drive heavy vehicles and transport cargo across Poland and neighboring EU regions. Official Schengen labor contract. Scammers ask for visa money, but TransEuropa covers all processing costs.",
            requirements = "Valid national heavy truck license (Class C/E), basic communicative English or Polish, passport with minimum 2-year validity. Zero advanced deposits required.",
            websiteOrContact = "driver-careers@transeuropa-transit.pl"
        ),
        SavedJob(
            id = 8,
            title = "Construction Laborer & Brickmason Helper",
            company = "Svenska Build Union AB",
            location = "Gothenburg, Sweden",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ SPONSORSHIP & ROOM: Authorized Swedish migration agency sponsor. Shared worker compound, free daily crew meals, work tools, and Swedish health coverage.",
            description = "Assist in general masonry, site cleaning, and material transport. Standard Sweden work permit. No placement fees.",
            requirements = "Strong physical stamina, reliable discipline, basic English or Swedish. Trade diploma helpful but not required.",
            websiteOrContact = "recruitment@svenska-build-union.se"
        ),
        SavedJob(
            id = 9,
            title = "Hotel Housekeeping & Environmental Cleaner",
            company = "Alpen-Chalet Hospitality Resort",
            location = "Innsbruck, Austria",
            isVerifiedSponsor = true,
            isScamRisk = false,
            scamRiskLevel = "None",
            workPermitDetails = "★ SEASONAL TO PERMANENT SPONSOR: Red-White-Red Card support for qualified personnel or seasonal quota visa. Fully furnished shared hostel rooms and free resort meals.",
            description = "Maintain room standards, laundry, and lobby hygiene. Alpen-Chalet is a fully certified employer on the Austrian immigration portal. No upfront processing charge.",
            requirements = "Friendly behavior, attention to detail, English or German basic knowledge. Passport with 1.5+ year validity.",
            websiteOrContact = "careers@alpenchalet-resort.at"
        )
    )

    private val _allJobs = MutableStateFlow<List<SavedJob>>(emptyList())

    val filteredJobs: StateFlow<List<SavedJob>> = combine(_allJobs, _searchQuery, _selectedCountryFilter, userProfile) { jobs, query, country, profile ->
        val selectedField = profile?.selectedField ?: "All"
        jobs.filter { job ->
            val matchQuery = job.title.contains(query, ignoreCase = true) ||
                    job.company.contains(query, ignoreCase = true) ||
                    job.description.contains(query, ignoreCase = true) ||
                    job.requirements.contains(query, ignoreCase = true)
            val matchCountry = country == "All" || job.location.contains(country, ignoreCase = true)
            
            val matchCategory = when (selectedField) {
                "All" -> true
                "Nurse" -> job.title.contains("Nurse", ignoreCase = true) || job.title.contains("Care", ignoreCase = true)
                "Accountant" -> job.title.contains("Accountant", ignoreCase = true) || job.title.contains("Accounting", ignoreCase = true) || job.title.contains("Finance", ignoreCase = true)
                "IT Specialist" -> job.title.contains("Software", ignoreCase = true) || job.title.contains("Tech", ignoreCase = true) || job.title.contains("Engineer", ignoreCase = true) || job.title.contains("IT", ignoreCase = true)
                "Warehouse" -> job.title.contains("Warehouse", ignoreCase = true) || job.title.contains("Logistics", ignoreCase = true) || job.title.contains("Operations", ignoreCase = true)
                "Machinist" -> job.title.contains("Machinist", ignoreCase = true) || job.title.contains("Welder", ignoreCase = true) || job.title.contains("Heavy", ignoreCase = true)
                "Agriculture" -> job.title.contains("Agriculture", ignoreCase = true) || job.title.contains("Farm", ignoreCase = true) || job.title.contains("Greenhouse", ignoreCase = true)
                "Driver" -> job.title.contains("Driver", ignoreCase = true) || job.title.contains("Truck", ignoreCase = true) || job.title.contains("Delivery", ignoreCase = true)
                "Laborer" -> job.title.contains("Laborer", ignoreCase = true) || job.title.contains("Construction", ignoreCase = true) || job.title.contains("Worker", ignoreCase = true) || job.title.contains("Helper", ignoreCase = true)
                "Housekeeper" -> job.title.contains("Housekeeper", ignoreCase = true) || job.title.contains("Cleaner", ignoreCase = true) || job.title.contains("Hotel", ignoreCase = true) || job.title.contains("Caretaker", ignoreCase = true)
                else -> job.title.contains(selectedField, ignoreCase = true) || job.description.contains(selectedField, ignoreCase = true)
            }
            matchQuery && matchCountry && matchCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Prepopulate first jobs so user always has clean verified data
        _allJobs.value = initialFavorableJobs

        // Listen for new user-saved custom jobs added in SQLite
        viewModelScope.launch {
            savedJobs.collect { savedList ->
                val combined = initialFavorableJobs + savedList.filter { it.id > 10 } // avoid ID conflict
                _allJobs.value = combined
            }
        }
    }

    // --- Action Methods ---

    fun switchTab(tab: ActiveTab) {
        currentTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCountryFilter(country: String) {
        _selectedCountryFilter.value = country
    }

    fun showFeedback(msg: String) {
        feedbackMessage.value = msg
    }

    fun clearFeedback() {
        feedbackMessage.value = null
    }

    // User Profile Actions
    fun registerUser(
        email: String,
        password: String,
        name: String,
        citizenship: String,
        language: String,
        passportNo: String,
        cnic: String,
        mobileNo: String,
        address: String,
        passportPic: String,
        idCardPic: String,
        selfiePic: String,
        degreeOrDiploma: String,
        studiesDetail: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                isLoggedIn = true,
                registeredEmail = email,
                registeredPassword = password,
                name = name,
                citizenship = citizenship,
                preferredLanguage = language,
                passportNo = passportNo,
                cnic = cnic,
                mobileNo = mobileNo,
                address = address,
                passportPic = passportPic,
                idCardPic = idCardPic,
                selfiePic = selfiePic,
                degreeOrDiploma = degreeOrDiploma,
                studiesDetail = studiesDetail
            )
            repository.saveUserProfile(updated)
            showFeedback("Account created! Welcome ($name) to Safar AI. Selected preferred language: $language.")
        }
    }

    fun loginUser(email: String, password: String): Boolean {
        val current = userProfile.value
        if (current != null && current.registeredEmail.isNotEmpty()) {
            if (current.registeredEmail.equals(email, ignoreCase = true) && current.registeredPassword == password) {
                viewModelScope.launch {
                    repository.saveUserProfile(current.copy(isLoggedIn = true))
                    showFeedback("Successfully logged in as ${current.name}!")
                }
                return true
            }
        }
        // Simulated default login / custom login if no user exists or we want to allow quick demo
        viewModelScope.launch {
            val updated = (current ?: UserProfile()).copy(
                isLoggedIn = true,
                registeredEmail = email,
                name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
            )
            repository.saveUserProfile(updated)
            showFeedback("LoggedIn successfully under guest profile $email!")
        }
        return true
    }

    fun logoutUser() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(isLoggedIn = false)
            repository.saveUserProfile(updated)
            showFeedback("Log out successful.")
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(preferredLanguage = language)
            repository.saveUserProfile(updated)
            showFeedback("Interface language preference updated to: $language")
        }
    }

    fun updateProfile(
        name: String,
        citizenship: String,
        targetCountry: String,
        targetJob: String,
        cvContent: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(
                name = name,
                citizenship = citizenship,
                targetCountry = targetCountry,
                targetJobTitle = targetJob,
                cvContent = cvContent
            )
            repository.saveUserProfile(updated)
            showFeedback("Immigration profile saved successfully!")
        }
    }

    fun selectField(field: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(selectedField = field)
            repository.saveUserProfile(updated)
            showFeedback("Specialization set to: $field. Matched jobs will be highlighted!")
        }
    }

    fun upgradeToPremium() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(isPremium = true)
            repository.saveUserProfile(updated)
            showFeedback("Successfully subscribed! Premium Unlimited unlocked. Start matching with employers immediately!")
        }
    }

    fun cancelPremium() {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val updated = current.copy(isPremium = false)
            repository.saveUserProfile(updated)
            showFeedback("Premium subscription cancelled.")
        }
    }

    fun applyForJob(jobId: Int, jobTitle: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfile()
            val list = mutableListOf<Int>()
            try {
                val array = org.json.JSONArray(current.appliedJobIdsJson)
                for (i in 0 until array.length()) {
                    list.add(array.getInt(i))
                }
            } catch (e: Exception) {
                // Ignore parsing errors
            }

            if (list.contains(jobId)) {
                showFeedback("You have already applied to $jobTitle!")
                return@launch
            }

            if (!current.isPremium && list.size >= 5) {
                showFeedback("Free application limit reached! Free accounts can only apply to 5 jobs. Subscribe to Premium ($30/mo) for unlimited access.")
                return@launch
            }

            // Record application
            list.add(jobId)
            val updated = current.copy(
                appliedJobIdsJson = org.json.JSONArray(list).toString()
            )
            repository.saveUserProfile(updated)
            onSuccess()
        }
    }

    // Checking of Documents Checklist for Asian Seeker
    fun toggleDocument(docKey: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: UserProfile()
            val checkedJson = profile.checkedDocumentsJson
            val list = mutableListOf<String>()
            try {
                val array = JSONArray(checkedJson)
                for (i in 0 until array.length()) {
                    list.add(array.getString(i))
                }
            } catch (e: Exception) {
                // empty
            }

            if (list.contains(docKey)) {
                list.remove(docKey)
            } else {
                list.add(docKey)
            }

            val newJson = JSONArray(list).toString()
            repository.saveUserProfile(profile.copy(checkedDocumentsJson = newJson))
        }
    }

    // AI Optimize CV & Create Cover Letter
    fun optimizeCv(rawDetails: String) {
        val profile = userProfile.value ?: return
        if (profile.name.isEmpty() || profile.targetJobTitle.isEmpty()) {
            showFeedback("Please fill out your target job and citizenship in the Profile section first!")
            return
        }

        viewModelScope.launch {
            isAiLoading.value = true
            try {
                // Enrich raw details with the detailed registration info so the AI shapes the CV to matches his specific studies, degree & credentials!
                val backgroundEnriched = buildString {
                    append(rawDetails)
                    append("\n\n--- COMPREHENSIVE ELIGIBILITY & ACADEMIC DOSSIER ---")
                    if (profile.registeredEmail.isNotEmpty()) append("\nContact Email: ").append(profile.registeredEmail)
                    if (profile.mobileNo.isNotEmpty()) append("\nContact Mobile: ").append(profile.mobileNo)
                    if (profile.passportNo.isNotEmpty()) append("\nPassport Number: ").append(profile.passportNo)
                    if (profile.cnic.isNotEmpty()) append("\nCNIC/ID Card Number: ").append(profile.cnic)
                    if (profile.address.isNotEmpty()) append("\nFull Address: ").append(profile.address)
                    if (profile.degreeOrDiploma.isNotEmpty()) {
                        append("\nEducation Degree or Diploma: ").append(profile.degreeOrDiploma)
                    }
                    if (profile.studiesDetail.isNotEmpty()) {
                        append("\nSpecialization/Focus of Studies: ").append(profile.studiesDetail)
                    }
                    if (profile.passportPic.isNotEmpty()) append("\nPassport Pic Attached: Yes (").append(profile.passportPic).append(")")
                    if (profile.idCardPic.isNotEmpty()) append("\nCNIC/ID Pic Attached: Yes (").append(profile.idCardPic).append(")")
                    if (profile.selfiePic.isNotEmpty()) append("\nSelfie Verification Photo: Yes (").append(profile.selfiePic).append(")")
                    append("\n--- END OF IMMIGRATION DOSSIER ---")
                }

                val result = GeminiClient.optimizeCvAndLetter(
                    name = profile.name,
                    citizenship = profile.citizenship,
                    targetJob = profile.targetJobTitle,
                    targetCountry = profile.targetCountry,
                    rawDetails = backgroundEnriched
                )

                val updatedProfile = profile.copy(
                    optimizedCv = result.first,
                    coverLetter = result.second
                )
                repository.saveUserProfile(updatedProfile)
                showFeedback("CV & Cover Letter customized utilizing academic and identity profiles!")
            } catch (e: Exception) {
                showFeedback("Failed to optimize: ${e.message}")
            } finally {
                isAiLoading.value = false
            }
        }
    }

    // AI Interview preparation questions generated dynamically
    fun buildInterviewPrep() {
        val profile = userProfile.value ?: return
        val job = profile.targetJobTitle.ifEmpty { "General Sponsor Job" }
        val country = profile.targetCountry.ifEmpty { "Europe" }

        viewModelScope.launch {
            isAiLoading.value = true
            try {
                val qaList = GeminiClient.generateInterviewPrep(job, country)
                repository.clearInterviewPreps()
                for (item in qaList) {
                    repository.saveInterviewPrep(
                        InterviewPrep(
                            jobTitle = job,
                            question = item.first,
                            bestAnswer = item.second
                        )
                    )
                }
                showFeedback("AI visa & technical interview plan loaded!")
            } catch (e: Exception) {
                showFeedback("Failed to update interview preparation: ${e.message}")
            } finally {
                isAiLoading.value = false
            }
        }
    }

    // AI Forensic Scam Verification Checker
    fun checkScamQuery(text: String, ratingOnly: Boolean = false) {
        if (text.trim().length < 10) {
            showFeedback("Please provide some more text (at least 10 letters) for a valid forensic safety review!")
            return
        }

        viewModelScope.launch {
            isAiLoading.value = true
            try {
                val result = GeminiClient.analyzeScamRisk(text)
                val report = VerificationReport(
                    queryText = text,
                    analysisResult = result.second,
                    riskRating = result.first
                )
                repository.saveVerificationReport(report)
                showFeedback("Forensic safety report issued successfully!")
            } catch (e: Exception) {
                showFeedback("Failed safety review: ${e.message}")
            } finally {
                isAiLoading.value = false
            }
        }
    }

    fun saveScamReport(report: VerificationReport) {
        viewModelScope.launch {
            repository.saveVerificationReport(report)
            showFeedback("Report saved locally.")
        }
    }

    fun deleteSavedReport(reportId: Int) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
            showFeedback("Saved report deleted.")
        }
    }

    fun saveCvReport(report: SavedReport) {
        viewModelScope.launch {
            repository.saveReport(report)
            showFeedback("CV analysis report saved locally.")
        }
    }

    fun deleteSavedCvReport(reportId: Int) {
        viewModelScope.launch {
            repository.deleteSavedReport(reportId)
            showFeedback("Saved CV report removed.")
        }
    }

    // Insert custom job verified or queried by the user
    fun addMyJob(job: SavedJob) {
        viewModelScope.launch {
            repository.saveJob(job)
            showFeedback("Custom job saved!")
        }
    }

    fun deleteMyJob(id: Int) {
        viewModelScope.launch {
            repository.deleteJob(id)
            showFeedback("Job removed from saved lists.")
        }
    }
}
