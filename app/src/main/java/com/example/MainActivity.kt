package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.ActiveTab
import com.example.ui.JobViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContentScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContentScreen() {
    val viewModel: JobViewModel = viewModel()
    val currentTab by viewModel.currentTab.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val filteredJobs by viewModel.filteredJobs.collectAsState()
    val savedJobsList by viewModel.savedJobs.collectAsState()
    val reports by viewModel.verificationReports.collectAsState()
    val savedReports by viewModel.savedReports.collectAsState()
    val interviewPreps by viewModel.interviewPreps.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCountry by viewModel.selectedCountryFilter.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Clipboard reference for copying results
    val clipboardManager = LocalClipboardManager.current

    // Observe feedback for showing toasts
    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.clearFeedback()
        }
    }

    // Interactive Dialog state for simulated AI auto-apply process
    var showApplyDialog by remember { mutableStateOf(false) }
    var activeApplyJobTitle by remember { mutableStateOf("") }
    val applyProgressStepState = remember { mutableStateOf(0) }
    val applySteps = listOf(
        "Verifying Asian Passport and Educational credentials matches Europe Blue Card / Work Permit criteria...",
        "Calling Gemini AI Model output layers to craft optimized Cover Letter specifically matching employer's requirements...",
        "Adapting qualifications into a Europass-standard JSON package matching EU Immigration regulation...",
        "Simulating secure connection with the certified employer's HR visa system...",
        "SUCCESS! Application submitted securely. We will notify you if sponsor schedules an interview under Safe-Imm rules!"
    )

    // Helper functions
    fun triggerSimulatedApply(jobId: Int, jobTitle: String) {
        if (userProfile?.name.isNullOrBlank() || userProfile?.citizenship.isNullOrBlank()) {
            viewModel.showFeedback("Please complete your Passport Immigration Profile in the Profile Card first!")
            return
        }
        viewModel.applyForJob(jobId, jobTitle) {
            activeApplyJobTitle = jobTitle
            applyProgressStepState.value = 0
            showApplyDialog = true
            coroutineScope.launch {
                for (step in 1..applySteps.size) {
                    delay(1800)
                    applyProgressStepState.value = step
                }
            }
        }
    }

    if (userProfile == null || !userProfile!!.isLoggedIn) {
        OnboardingAuthScreen(
            userProfile = userProfile,
            onRegister = { email, pass, name, citizen, lang, passNo, cnic, mob, addr, passImg, idImg, selfImg, deg, study ->
                viewModel.registerUser(email, pass, name, citizen, lang, passNo, cnic, mob, addr, passImg, idImg, selfImg, deg, study)
            },
            onLogin = { email, pass ->
                viewModel.loginUser(email, pass)
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = "Safar Logo",
                            tint = WarningGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "Safar AI",
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp
                            )
                            Text(
                                "Smart AI Immigration & Remote Job Match",
                                color = ContentGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkCharcoal,
                    titleContentColor = OffWhite
                ),
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarmMediumGray)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(SageGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "SECURE",
                                color = SageGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = WarmMediumGray,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("main_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentTab == ActiveTab.JOBS,
                    onClick = { viewModel.switchTab(ActiveTab.JOBS) },
                    icon = { Icon(Icons.Default.Work, contentDescription = "Jobs") },
                    label = { Text("Sponsors") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_jobs")
                )
                NavigationBarItem(
                    selected = currentTab == ActiveTab.DOCUMENTS,
                    onClick = { viewModel.switchTab(ActiveTab.DOCUMENTS) },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Documents") },
                    label = { Text("Doc Guide") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_docs")
                )
                NavigationBarItem(
                    selected = currentTab == ActiveTab.CV_BUILDER,
                    onClick = { viewModel.switchTab(ActiveTab.CV_BUILDER) },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "CV Builder") },
                    label = { Text("AI CV") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_cv")
                )
                NavigationBarItem(
                    selected = currentTab == ActiveTab.INTERVIEW,
                    onClick = { viewModel.switchTab(ActiveTab.INTERVIEW) },
                    icon = { Icon(Icons.Default.Help, contentDescription = "Interview") },
                    label = { Text("Prep") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_prep")
                )
                NavigationBarItem(
                    selected = currentTab == ActiveTab.SCAM_GUARD,
                    onClick = { viewModel.switchTab(ActiveTab.SCAM_GUARD) },
                    icon = { Icon(Icons.Default.Security, contentDescription = "Scam Guard") },
                    label = { Text("Anti-Scam") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_scam_guard")
                )
                NavigationBarItem(
                    selected = currentTab == ActiveTab.SAVED_REPORTS,
                    onClick = { viewModel.switchTab(ActiveTab.SAVED_REPORTS) },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "Saved Reports") },
                    label = { Text("Saved") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IceBlue,
                        selectedTextColor = IceBlue,
                        unselectedIconColor = ContentGray,
                        unselectedTextColor = ContentGray,
                        indicatorColor = DarkCharcoal
                    ),
                    modifier = Modifier.testTag("nav_saved_reports")
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(DarkCharcoal, DarkCharcoal, Color(0xFF131416))
                    )
                )
                .padding(paddingValues)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Background Profile quick summary showing immigration status
                ProfileSummaryHeader(
                    userProfile = userProfile,
                    onSaveProfile = { name, citizenship, country, job, cv ->
                        viewModel.updateProfile(name, citizenship, country, job, cv)
                    },
                    onUpgradePremium = { viewModel.upgradeToPremium() },
                    onCancelPremium = { viewModel.cancelPremium() },
                    onLanguageChange = { viewModel.updateLanguage(it) },
                    onLogout = { viewModel.logoutUser() }
                )

                // Tab Switcher Render
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "TabTransition"
                    ) { targetTab ->
                        when (targetTab) {
                            ActiveTab.JOBS -> JobsTabContent(
                                query = searchQuery,
                                selectedCountry = selectedCountry,
                                selectedField = userProfile?.selectedField ?: "All",
                                results = filteredJobs,
                                isAiLoading = isAiLoading,
                                appliedJobIdsJson = userProfile?.appliedJobIdsJson ?: "[]",
                                onQueryChange = { viewModel.setSearchQuery(it) },
                                onCountryChange = { viewModel.setCountryFilter(it) },
                                onFieldChange = { viewModel.selectField(it) },
                                onApply = { id, title -> triggerSimulatedApply(id, title) },
                                onVerifyLink = { link ->
                                    viewModel.switchTab(ActiveTab.SCAM_GUARD)
                                    viewModel.checkScamQuery("Verification request for Job Web Link or Recruit Contact: $link")
                                },
                                onImportJob = { pastedText ->
                                    viewModel.showFeedback("Direct European ad imported! Performing safety verification & CV design auto-match...")
                                    viewModel.checkScamQuery(pastedText)
                                    viewModel.optimizeCv(pastedText)
                                    viewModel.switchTab(ActiveTab.CV_BUILDER)
                                }
                            )
                            ActiveTab.DOCUMENTS -> DocumentsTabContent(
                                userProfile = userProfile,
                                onDocToggled = { viewModel.toggleDocument(it) }
                            )
                            ActiveTab.CV_BUILDER -> CvBuilderTabContent(
                                profile = userProfile,
                                isAiLoading = isAiLoading,
                                onOptimize = { rawBackground -> viewModel.optimizeCv(rawBackground) },
                                onSaveCvReport = { report -> viewModel.saveCvReport(report) },
                                clipboardManager = clipboardManager
                            )
                            ActiveTab.INTERVIEW -> InterviewTabContent(
                                interviewList = interviewPreps,
                                userProfile = userProfile,
                                isAiLoading = isAiLoading,
                                onLoadPrep = { viewModel.buildInterviewPrep() }
                            )
                            ActiveTab.SCAM_GUARD -> ScamGuardTabContent(
                                reports = reports,
                                isAiLoading = isAiLoading,
                                onRunCheck = { query -> viewModel.checkScamQuery(query) }
                            )
                            ActiveTab.SAVED_REPORTS -> SavedReportsTabContent(
                                scamReports = reports,
                                cvReports = savedReports,
                                onDeleteScamReport = { viewModel.deleteSavedReport(it) },
                                onDeleteCvReport = { viewModel.deleteSavedCvReport(it) }
                            )
                        }
                    }
                }
            }

            // Global AI Loading Overlay
            if (isAiLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xD00B0F19)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(color = IceBlue, strokeWidth = 3.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Analyzing with Gemini Security Engine...",
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Identifying visa trap risks, formatting European metrics and translating requirements securely.",
                                color = ContentGray,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Simulated AI apply dialog
            if (showApplyDialog) {
                Dialog(onDismissRequest = { if (applyProgressStepState.value >= applySteps.size) showApplyDialog = false }) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (applyProgressStepState.value < applySteps.size) Icons.Default.ContactSupport else Icons.Default.CheckCircle,
                                contentDescription = "Apply icon",
                                tint = if (applyProgressStepState.value < applySteps.size) IceBlue else SageGreen,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "AI Sponsorship Application",
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                activeApplyJobTitle,
                                color = IceBlue,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Step Progress Indicator
                            if (applyProgressStepState.value < applySteps.size) {
                                LinearProgressIndicator(
                                    progress = { (applyProgressStepState.value + 1).toFloat() / applySteps.size },
                                    color = IceBlue,
                                    trackColor = DarkCharcoal,
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    applySteps[applyProgressStepState.value.coerceAtMost(applySteps.size - 1)],
                                    color = OffWhite,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SageGreen.copy(alpha = 0.15f))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        applySteps.last(),
                                        color = SageGreen,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { showApplyDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                                ) {
                                    Text("Got it, thank you!", color = DarkCharcoal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

// --- Composable Subcomponents ---

@Composable
fun ProfileSummaryHeader(
    userProfile: UserProfile?,
    onSaveProfile: (name: String, citizenship: String, country: String, job: String, cv: String) -> Unit,
    onUpgradePremium: () -> Unit,
    onCancelPremium: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onLogout: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Input States
    var nameInput by remember { mutableStateOf("") }
    var citizenInput by remember { mutableStateOf("") }
    var targetCountryInput by remember { mutableStateOf("") }
    var targetJobInput by remember { mutableStateOf("") }
    var rawCvInput by remember { mutableStateOf("") }

    // Synchronize state when db loads profile
    LaunchedEffect(userProfile) {
        userProfile?.let {
            nameInput = it.name
            citizenInput = it.citizenship
            targetCountryInput = it.targetCountry
            targetJobInput = it.targetJobTitle
            rawCvInput = it.cvContent
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // New Interactive Account Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MailOutline,
                        contentDescription = "EmailIcon",
                        tint = ContentGray,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = userProfile?.registeredEmail?.ifEmpty { "guest@safarai.com" } ?: "guest@safarai.com",
                        color = ContentGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = "LangIcon",
                        tint = ContentGray,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${userProfile?.preferredLanguage ?: "English"} ↻",
                        color = WarningGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(WarningGold.copy(alpha = 0.1f))
                            .clickable {
                                val languagesList = listOf("English", "Urdu", "Hindi", "Arabic", "German", "Romanian")
                                val currentIdx = languagesList.indexOf(userProfile?.preferredLanguage ?: "English")
                                val nextIdx = if (currentIdx == -1) 0 else (currentIdx + 1) % languagesList.size
                                onLanguageChange(languagesList[nextIdx])
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "Sign Out 🚪",
                    color = AlertRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onLogout() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            HorizontalDivider(color = ContentGray.copy(alpha = 0.08f), modifier = Modifier.padding(bottom = 6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile icon",
                        tint = if (userProfile?.name.isNullOrBlank()) AlertRed else SageGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (userProfile?.name.isNullOrBlank()) "INCOMPLETE PROFILE (Set status to search safely)"
                        else "Profile: ${userProfile?.name} (${userProfile?.citizenship} citizen)",
                        color = if (userProfile?.name.isNullOrBlank()) AlertRed else OffWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (expanded) "Hide Profile" else "Edit Passport Info", color = IceBlue, fontSize = 12.sp)
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = IceBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "To match visas & protect yourself from work-permit frauds, please enter your correct biographical credentials below. Scammer agents will try to ignore these fields—fill them to prevent forgery.",
                    color = ContentGray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Your Full Name (As in Passport)") },
                    textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("profile_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IceBlue,
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = IceBlue,
                        unfocusedLabelColor = ContentGray
                    )
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = citizenInput,
                        onValueChange = { citizenInput = it },
                        label = { Text("Citizenship (e.g., Pakistan)") },
                        textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                        modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceBlue,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = IceBlue,
                            unfocusedLabelColor = ContentGray
                        )
                    )
                    OutlinedTextField(
                        value = targetCountryInput,
                        onValueChange = { targetCountryInput = it },
                        label = { Text("Target Country (e.g. Germany)") },
                        textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                        modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceBlue,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = IceBlue,
                            unfocusedLabelColor = ContentGray
                        )
                    )
                }

                OutlinedTextField(
                    value = targetJobInput,
                    onValueChange = { targetJobInput = it },
                    label = { Text("Target Job Title (e.g. Electrician, Software)") },
                    textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IceBlue,
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = IceBlue,
                        unfocusedLabelColor = ContentGray
                    )
                )

                Button(
                    onClick = {
                        onSaveProfile(nameInput, citizenInput, targetCountryInput, targetJobInput, rawCvInput)
                        expanded = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IceBlue),
                    modifier = Modifier.align(Alignment.End).testTag("save_profile_button")
                ) {
                    Text("Save Official Profile", color = DeepContrastBlue, fontWeight = FontWeight.Bold)
                }
            } else if (!userProfile?.name.isNullOrBlank()) {
                // Display brief mini indicators
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Target: ${userProfile?.targetJobTitle} in ${userProfile?.targetCountry}", color = IceBlue, fontSize = 11.sp)
                    Text("PCC Legalized: YES", color = SageGreen, fontSize = 11.sp)
                }
            }

            // Beautiful interactive Subscription & Applied Count status bar
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ContentGray.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(10.dp))

            val appliedJson = userProfile?.appliedJobIdsJson ?: "[]"
            val appliedCount = try {
                org.json.JSONArray(appliedJson).length()
            } catch (e: Exception) {
                0
            }

            val isPremium = userProfile?.isPremium ?: false

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isPremium) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SageGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = SageGreen, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PRO UNLIMITED MEMBER", color = SageGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Applied: $appliedCount / Unlimited • $30/mo",
                            color = OffWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    TextButton(
                        onClick = onCancelPremium,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Downgrade", color = AlertRed.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(WarningGold.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("FREE TIER", color = WarningGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Applications Used: $appliedCount / 5",
                            color = OffWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Button(
                        onClick = onUpgradePremium,
                        colors = ButtonDefaults.buttonColors(containerColor = WarningGold),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("👑 Unlock Direct Sponsor Matches ($30/mo)", color = Color(0xFF1E1E1E), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: JOBS TAB CONTENT
// ==========================================
@Composable
fun JobsTabContent(
    query: String,
    selectedCountry: String,
    selectedField: String,
    results: List<SavedJob>,
    isAiLoading: Boolean,
    appliedJobIdsJson: String,
    onQueryChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onFieldChange: (String) -> Unit,
    onApply: (Int, String) -> Unit,
    onVerifyLink: (String) -> Unit,
    onImportJob: (String) -> Unit
) {
    // Local list of applied job IDs
    val appliedList = remember(appliedJobIdsJson) {
        try {
            val array = org.json.JSONArray(appliedJobIdsJson)
            val list = mutableListOf<Int>()
            for (i in 0 until array.length()) {
                list.add(array.getInt(i))
            }
            list
        } catch (e: Exception) {
            emptyList<Int>()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Industry / Need Switcher
        Text(
            "CHOOSE YOUR FIELD / SPECIALIZATION",
            color = ContentGray,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 6.0.dp)
        )

        val specialties = listOf(
            "All" to "🌍 All Fields",
            "Nurse" to "🩺 Nurse / Healthcare",
            "Accountant" to "💼 Accountant / Finance",
            "IT Specialist" to "💻 IT Specialist / Developer",
            "Warehouse" to "📦 Warehouse & Logistics",
            "Machinist" to "⚙️ Machinist & Welder",
            "Agriculture" to "🌾 Agriculture & Farming"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            specialties.forEach { (key, display) ->
                val isSelected = selectedField == key
                FilterChip(
                    selected = isSelected,
                    onClick = { onFieldChange(key) },
                    label = { Text(display, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WarningGold,
                        selectedLabelColor = Color(0xFF1E1E1E),
                        containerColor = WarmMediumGray,
                        labelColor = ContentGray
                    ),
                    border = BorderStroke(1.dp, if (isSelected) WarningGold else ContentGray.copy(alpha = 0.2f))
                )
            }
        }

        // --- EXPANDABLE FREE EUROPE PORTALS CARD ---
        var showPortals by remember { mutableStateOf(false) }
        var rawAdPasteInput by remember { mutableStateOf("") }
        var selectedPortalInfo by remember { mutableStateOf<String?>(null) }

        Card(
            colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
            border = BorderStroke(1.dp, if (showPortals) WarningGold else IceBlue.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .animateContentSize()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPortals = !showPortals },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Globe Icon",
                            tint = WarningGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "🔗 DIRECT FREE EUROPE OFFICIAL PORTALS",
                                color = OffWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                "Employer Direct Postings & Fast AI Apply Adapter",
                                color = ContentGray,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showPortals) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = ContentGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (showPortals) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Safar AI connects you directly to the top official European platforms. Employers upload thousands of free positions here with legal sponsorship. Tap any portal to copy its link, or use the scanner below:",
                        color = ContentGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // 4 Portal Quick Buttons
                    val officialPortals = listOf(
                        Triple("🇪🇺 EURES Portal", "eures.europa.eu", "Over 3.2 Million jobs. Features direct visa filters for non-EU candidates globally."),
                        Triple("🇩🇪 Make It In Germany", "make-it-in-germany.com", "Germany's direct government platform for qualified professionals with fast-track visa routing."),
                        Triple("🇵🇱 Praca.gov.pl", "praca.gov.pl", "Poland's official labor registry displaying Type-A Voivodeship work permit opportunities."),
                        Triple("🇳🇱 Werk Netherlands", "werk.nl", "The official public tool for Netherlands sponsorship and IND registered employer lists.")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        officialPortals.forEach { (name, link, details) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DarkCharcoal)
                                    .clickable {
                                        selectedPortalInfo = "$name ($link):\n$details"
                                    }
                                    .border(1.dp, IceBlue.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(name, color = OffWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Official Link ↗", color = IceBlue, fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    // Selected portal info details
                    selectedPortalInfo?.let { info ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkCharcoal)
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(info, color = OffWhite, fontSize = 11.sp, lineHeight = 15.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "✨ Tip: Paste any job description from this portal into the AI Matching tool below to instantly optimize your CV & cover letter!",
                                    color = WarningGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    HorizontalDivider(color = ContentGray.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                    // Scanner box
                    Text(
                        "📥 AI FAST EXPORT & MATCH SCANNER",
                        color = WarningGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        "Paste any job description, requirements, or web copy-pasted details from EURES/Make-it-in-Germany portals here:",
                        color = ContentGray,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = rawAdPasteInput,
                        onValueChange = { rawAdPasteInput = it },
                        placeholder = { Text("Example: 'German healthcare facility seeks international nurses. Fully funded visa sponsorship, airport pickups, B1 German prerequisite...'", color = ContentGray, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(bottom = 8.dp)
                            .testTag("portal_import_input"),
                        textStyle = TextStyle(color = OffWhite, fontSize = 12.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceBlue,
                            unfocusedBorderColor = DarkCharcoal,
                            focusedContainerColor = DarkCharcoal,
                            unfocusedContainerColor = DarkCharcoal
                        )
                    )

                    Button(
                        onClick = {
                            if (rawAdPasteInput.isNotBlank()) {
                                onImportJob(rawAdPasteInput)
                                rawAdPasteInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("portal_import_submit_button"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            "⚡ Verify Ad & Map AI CV Adaptations ($30/mo Premium includes Auto-Apply)",
                            color = Color(0xFF1E1E1E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Search & Country Filter Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search title, keywords...", color = ContentGray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ContentGray, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = OffWhite, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IceBlue,
                    unfocusedBorderColor = WarmMediumGray,
                    focusedContainerColor = WarmMediumGray,
                    unfocusedContainerColor = WarmMediumGray
                ),
                singleLine = true
            )
        }

        // Country recommendation quick chips
        val countries = listOf("All", "Germany", "Poland", "Netherlands", "Romania", "Estonia")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            countries.forEach { country ->
                FilterChip(
                    selected = selectedCountry == country,
                    onClick = { onCountryChange(country) },
                    label = { Text(country, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IceBlue,
                        selectedLabelColor = DeepContrastBlue,
                        containerColor = WarmMediumGray,
                        labelColor = ContentGray
                    ),
                    border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f))
                )
            }
        }

        // Job list header detailing safety
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Verified Sponsor Listings (${results.size})",
                color = OffWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = SageGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Safe",
                            tint = SageGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("100% REGULATED SPONSORS", color = SageGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = "None", tint = WarningGold, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No pre-verified jobs matching database filtration terms.", color = ContentGray, fontSize = 13.sp)
                    Text("Select 'All Fields' or change country filters above.", color = ContentGray.copy(alpha = 0.7f), fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(results, key = { it.id }) { job ->
                    val isMatchedField = selectedField != "All" && (
                        job.title.contains(selectedField, ignoreCase = true) ||
                        job.description.contains(selectedField, ignoreCase = true) ||
                        job.requirements.contains(selectedField, ignoreCase = true)
                    )
                    val hasApplied = appliedList.contains(job.id)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(
                            1.dp, 
                            if (isMatchedField) WarningGold.copy(alpha = 0.6f) else ContentGray.copy(alpha = 0.15f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Top Row: Title, Company, Status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(job.title, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${job.company} • ${job.location}", color = IceBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SageGreen.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("VERIFIED SPONSOR", color = SageGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (isMatchedField) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(WarningGold.copy(alpha = 0.2f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = WarningGold, modifier = Modifier.size(10.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text("AI BEST MATCH", color = WarningGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // --- VERY CLEAR FUNDING CLASSIFICATION DISPLAY ---
                            val isFullyFunded = job.workPermitDetails.contains("FULLY FUNDED", ignoreCase = true)
                            val isPartiallyFunded = job.workPermitDetails.contains("PARTIALLY FUNDED", ignoreCase = true)

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isFullyFunded) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF0D9488), Color(0xFF0F766E))))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = OffWhite, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("★ FULLY FUNDED BY EMPLOYER (Visa + Air Ticket + Housing Covered)", color = OffWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else if (isPartiallyFunded) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1))))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = OffWhite, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("★ PARTIALLY FUNDED (Visa + Lodging Assistance Covered)", color = OffWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(Color(0xFF475569))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = OffWhite, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("★ VISA SPONSOR ONLY (Flight & accommodation not funded)", color = OffWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(job.description, color = OffWhite, fontSize = 13.sp, lineHeight = 18.sp)
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Requirements: ${job.requirements}", color = ContentGray, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Work permit & safety info block
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkCharcoal)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Visa Info",
                                            tint = IceBlue,
                                            modifier = Modifier.size(16.dp).padding(top = 1.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            job.workPermitDetails,
                                            color = OffWhite,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Applied status card banner if already applied
                            if (hasApplied) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SageGreen.copy(alpha = 0.12f)),
                                    border = BorderStroke(1.dp, SageGreen.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Applied", tint = SageGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Application secure! Credentials successfully submitted to ${job.company} with Schengen Legal Guard protection.",
                                            color = OffWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onApply(job.id, job.title) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (hasApplied) WarmMediumGray else IceBlue,
                                        contentColor = if (hasApplied) ContentGray else DeepContrastBlue
                                    ),
                                    border = if (hasApplied) BorderStroke(1.dp, ContentGray.copy(alpha = 0.3f)) else null,
                                    modifier = Modifier.weight(1.2f).testTag("sim_apply_button_${job.id}")
                                ) {
                                    Icon(
                                        imageVector = if (hasApplied) Icons.Default.Check else Icons.Default.Verified,
                                        contentDescription = "Apply",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (hasApplied) SageGreen else DeepContrastBlue
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (hasApplied) "Applied ✓" else "AI Apply on my Behalf",
                                        color = if (hasApplied) ContentGray else DeepContrastBlue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onVerifyLink(job.websiteOrContact) },
                                    border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.3f)),
                                    modifier = Modifier.weight(0.8f)
                                ) {
                                    Icon(Icons.Default.Shield, contentDescription = "Verify", modifier = Modifier.size(14.dp), tint = WarningGold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Verify Recruiter", color = WarningGold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: DOCUMENTS CHECKLIST TAB CONTENT
// ==========================================
@Composable
fun DocumentsTabContent(
    userProfile: UserProfile?,
    onDocToggled: (String) -> Unit
) {
    // Document specifications required specifically for Asian nationals moving to Europe 
    val docs = listOf(
        DocItem(
            key = "passport",
            title = "1. Indian/Pakistani/Asian Valid Passport",
            guide = "Ensure your passport is valid for at least 18-24 months from the targeted arrival date. Keep scanned colored copies ready.",
            scamTrap = "FRAUD ALERT: Scammers might ask for original passport couriered to their local office. NEVER hand over physical passports except directly at authorised biometric VFS/Embassy centers."
        ),
        DocItem(
            key = "europass_cv",
            title = "2. Europass Structured Resume",
            guide = "European employers expect candidates to conform strictly to the Europass Layout (no photographs, no marital/religion details, direct career metrics focus). Use our built-in AI CV tool to convert yours instantly.",
            scamTrap = "FRAUD ALERT: Agents charging USD 100+ to configure standard Europass resumes is a scam. It is generated 100% free online or natively inside this app!"
        ),
        DocItem(
            key = "legalized_degree",
            title = "3. Legalized Degrees / Apostillation",
            guide = "German and Polish consulates require your Bachelor/Diploma documents to be verified and attested. Undergo legal path: MEA (India), HEC/MOFA (Pakistan) then Embassy legal stamp.",
            scamTrap = "FRAUD ALERT: If any agent says 'no degrees needed, we can bypass MoFA verification via our ministry contact'—THIS IS A SCAM. Unverified educational claims result in immediate visa rejections and lifetime travel bans."
        ),
        DocItem(
            key = "pcc_clearance",
            title = "4. Police Clearance Certificate (PCC)",
            guide = "You MUST obtain a Police Character/Clearance Certificate from your local district headquarters within 3-6 months. The European embassy strictly demands this to verify you have zero criminal history.",
            scamTrap = "FRAUD ALERT: Registered PCCs cannot be bypassed or purchased from local dealers. Doing so will flag you immediately during biometric checks."
        ),
        DocItem(
            key = "work_contract",
            title = "5. Signed Binding Job Offer & Labor Permit",
            guide = "The actual employer in Germany/Poland must apply for your work permit at their local Chamber of Commerce (ZAV in Germany, Voivodship in Poland). They generate an official registration number.",
            scamTrap = "FRAUD ALERT: FAKE LABOUR CONTRACTS ARE THE NUMBER ONE IMMIGRATION SCAM! Legitimate employers do NOT charge money for contracts. Always double-check license details."
        ),
        DocItem(
            key = "english_ielts",
            title = "6. Educational Medium or Language Proficiency",
            guide = "To work in Europe, solid English (or local German/Polish B1) communication is mandatory. Prepare an IELTS certificate or a certified 'English Medium of Instruction' letter from your university registrar.",
            scamTrap = "FRAUD ALERT: Buying fraudulent IELTS results online or fake language guarantees is of high legal risk."
        )
    )

    // Parse checked documents JSON
    val checkedList = remember(userProfile?.checkedDocumentsJson) {
        val list = mutableListOf<String>()
        userProfile?.checkedDocumentsJson?.let { json ->
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    list.add(array.getString(i))
                }
            } catch (e: Exception) {
                // Ignore
            }
        }
        list
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Immigration Document Readiness Tracker", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Track your collected credentials. Every checked mark brings you closer to legal European migration. Be vigilant of local sub-agents asking for large sums of physical cash.",
                        color = ContentGray,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val progress = if (docs.isEmpty()) 0f else checkedList.size.toFloat() / docs.size
                    LinearProgressIndicator(
                        progress = { progress },
                        color = SageGreen,
                        trackColor = DarkCharcoal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${checkedList.size} of ${docs.size} Documents Secured (${(progress * 100).toInt()}%)", color = SageGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(docs) { item ->
            val isChecked = checkedList.contains(item.key)
            var showDetails by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = if (isChecked) WarmMediumGray else WarmMediumGray.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, if (isChecked) SageGreen.copy(alpha = 0.5f) else ContentGray.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { onDocToggled(item.key) },
                                colors = CheckboxDefaults.colors(checkedColor = SageGreen, checkmarkColor = DarkCharcoal)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                item.title,
                                color = if (isChecked) SageGreen else OffWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        IconButton(onClick = { showDetails = !showDetails }) {
                            Icon(
                                imageVector = if (showDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "View Guide Details",
                                tint = IceBlue
                            )
                        }
                    }

                    if (showDetails) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            item.guide,
                            color = OffWhite,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )

                        // Scam Warning Block
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AlertRed.copy(alpha = 0.12f))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Alert",
                                    tint = AlertRed,
                                    modifier = Modifier.size(16.dp).padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    item.scamTrap,
                                    color = AlertRed,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class DocItem(val key: String, val title: String, val guide: String, val scamTrap: String)

// ==========================================
// SCREEN 3: AI CV BUILDER OPTIMIZER CONTENT
// ==========================================
@Composable
fun CvBuilderTabContent(
    profile: UserProfile?,
    isAiLoading: Boolean,
    onOptimize: (String) -> Unit,
    onSaveCvReport: (SavedReport) -> Unit,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager
) {
    var rawBackgroundText by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Synchronize background text from existing loaded profile if available
    LaunchedEffect(profile) {
        profile?.let {
            if (rawBackgroundText.isEmpty() && it.cvContent.isNotEmpty()) {
                rawBackgroundText = it.cvContent
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
            border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI Europass CV & Visa Cover Letter Optimizer", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Convert your raw work experience into an official European formatted layout. Highlighting specific citizenship and immigration clearances maximizes your chance of a legal work permit sponsorship.",
                    color = ContentGray,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        if (profile == null || profile.name.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = "Alert", tint = AlertRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Warning: Please click 'Edit Passport Info' at the top and save your target job and citizenship before optimizing your CV!", color = OffWhite, fontSize = 13.sp)
                }
            }
        }

        Text("Paste Your Unstructured Experience / Current Job Duties:", color = OffWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
        
        OutlinedTextField(
            value = rawBackgroundText,
            onValueChange = { rawBackgroundText = it },
            placeholder = { Text("Example: I worked as an electrician in Lahore for 3 years. I did home wirings, fixed generators and worked at a small power factory. I have high school diploma.", color = ContentGray) },
            modifier = Modifier.fillMaxWidth().height(150.dp).padding(bottom = 16.dp).testTag("cv_raw_input"),
            textStyle = TextStyle(color = OffWhite),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = IceBlue,
                unfocusedBorderColor = WarmMediumGray,
                focusedContainerColor = WarmMediumGray,
                unfocusedContainerColor = WarmMediumGray
            )
        )

        Button(
            onClick = { onOptimize(rawBackgroundText) },
            colors = ButtonDefaults.buttonColors(containerColor = IceBlue),
            enabled = !isAiLoading && !profile?.name.isNullOrBlank(),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("optimize_cv_button")
        ) {
            Icon(Icons.Default.Verified, contentDescription = "Spark", tint = DeepContrastBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Optimize with Gemini AI", color = DeepContrastBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // Output Result Section
        if (profile != null && profile.optimizedCv.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = ContentGray.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))
            
            Text("Your Generated Documents", color = SageGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

            // Tab 1: Optimized Europass CV Text
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                border = BorderStroke(1.dp, SageGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("1. Optimized Europass CV Draft", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(profile.optimizedCv))
                            Toast.makeText(context, "Copied CV to Clipboard!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = IceBlue)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        profile.optimizedCv,
                        color = OffWhite,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 17.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkCharcoal)
                            .padding(12.dp)
                            .heightIn(max = 250.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
            }

            // Tab 2: Optimized Cover Letter
            if (profile.coverLetter.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                    border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Matching Visa Support Cover Letter", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(profile.coverLetter))
                                Toast.makeText(context, "Copied Cover Letter to Clipboard!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = IceBlue)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            profile.coverLetter,
                            color = OffWhite,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 17.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkCharcoal)
                                .padding(12.dp)
                                .heightIn(max = 250.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onSaveCvReport(
                            SavedReport(
                                type = "CV_ANALYSIS",
                                title = "CV report for ${profile.targetJobTitle.ifBlank { "your target role" }}",
                                rating = "AI Optimized",
                                summary = profile.optimizedCv.take(140),
                                fullJsonData = "Optimized CV:\n${profile.optimizedCv}\n\nCover Letter:\n${profile.coverLetter}"
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                ) {
                    Text("Save CV analysis", color = DarkCharcoal, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: INTERVIEW PREPPER TAB CONTENT
// ==========================================
@Composable
fun InterviewTabContent(
    interviewList: List<com.example.data.InterviewPrep>,
    userProfile: UserProfile?,
    isAiLoading: Boolean,
    onLoadPrep: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
            border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI Embassy & HR Interview Masterclass", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Moving to Europe on a work permit means passing difficult consular screening (questions about housing, accommodation fees, why you chose that country, details of the EU blue card). Gain actual confidence.",
                    color = ContentGray,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
        if (userProfile == null || userProfile.targetJobTitle.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.1f), contentColor = OffWhite),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = "Alert", tint = AlertRed)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Please complete your profile first (Target Job Title, Citizenship) to load customized Embassy prep context!", color = OffWhite, fontSize = 13.sp)
                }
            }
        } else {
            Button(
                onClick = onLoadPrep,
                colors = ButtonDefaults.buttonColors(containerColor = IceBlue),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("generate_prep_button"),
                enabled = !isAiLoading
            ) {
                Icon(Icons.Default.Shield, contentDescription = "Brain", tint = DeepContrastBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Interview Prep for ${userProfile.targetJobTitle}", color = DeepContrastBlue, fontWeight = FontWeight.Bold)
            }
        }

        if (interviewList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ContactSupport, contentDescription = "Help", tint = ContentGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No questions loaded. Click the button to start.", color = ContentGray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(interviewList) { item ->
                    var revealAnswer by remember { mutableStateOf(false) }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                        border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(IceBlue.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("PRO CONSULAR QUESTION", color = IceBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(item.question, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (revealAnswer) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DarkCharcoal)
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text("AI Suggested Compliance Answer:", color = SageGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(item.bestAnswer, color = OffWhite, fontSize = 12.sp, lineHeight = 17.sp)
                                    }
                                }
                            }

                            Button(
                                onClick = { revealAnswer = !revealAnswer },
                                colors = ButtonDefaults.buttonColors(containerColor = if (revealAnswer) ContentGray.copy(alpha = 0.15f) else IceBlue),
                                modifier = Modifier.padding(top = 12.dp).align(Alignment.End),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (revealAnswer) "Hide Strategic Answer" else "Reveal Suggested Strategic Answer",
                                    color = if (revealAnswer) OffWhite else DeepContrastBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: SCAM GUARD TAB CONTENT
// ==========================================
@Composable
fun ScamGuardTabContent(
    reports: List<com.example.data.VerificationReport>,
    isAiLoading: Boolean,
    onRunCheck: (String) -> Unit
) {
    var rawScannerText by remember { mutableStateOf("") }

    // Static safety items displaying major common European permit scams targeting Asian seekers
    val standardWarnings = listOf(
        ScamCategory(
            title = "Warning 1: Direct Advance Fee Scam (Fake Medical/Courier Fees)",
            desc = "Scammer agency promises a work permit but claims you must pay USD 150 - 500 for 'embassy insurance certificate' or 'express medical analysis paper'. Under European Union federal laws, registered employers pay all mandatory recruitment costs!"
        ),
        ScamCategory(
            title = "Warning 2: Fake Voivodeship Invitation Letter (Poland / Romania)",
            desc = "Scammers send a PDF with stamps claiming to be an official invitation. Always double check if the agency is listed on the national legal register. True labor invitations cost under USD 25-50 to issue."
        ),
        ScamCategory(
            title = "Warning 3: The Unregistered Sub-Agency Contract",
            desc = "Agencies in India or Pakistan claiming they have 'exclusive ministry quota' for Germany fruit pickers or Romania construction and demanding $6,000 upfront. Only pay officially licensed manpower exporters registered with national bureau lists!"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
            border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Forensic Visa Scam Detector", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Millions of hopeful workers lose their life savings to permit fraud. Paste any email, job offer text, or messages you received. Our Gemini AI will run forensic checks on scam markers.",
                    color = ContentGray,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        // Search Scanner Input
        Text("Paste Recruiter Message / Offer Letter Text / Email Pitch:", color = OffWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = rawScannerText,
            onValueChange = { rawScannerText = it },
            placeholder = { Text("Example: 'Greetings. We got your profile from LinkedIn. Your Germany visa is 100% guaranteed. Just pay 800 Euro processing fee into our local bank account to secure your biometric slot...'", color = ContentGray) },
            modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 12.dp).testTag("scam_guard_input"),
            textStyle = TextStyle(color = OffWhite),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = IceBlue,
                unfocusedBorderColor = WarmMediumGray,
                focusedContainerColor = WarmMediumGray,
                unfocusedContainerColor = WarmMediumGray
            )
        )

        Button(
            onClick = {
                onRunCheck(rawScannerText)
                rawScannerText = ""
            },
            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("scam_check_button"),
            enabled = !isAiLoading
        ) {
            Icon(Icons.Default.Security, contentDescription = "Shield Check", tint = OffWhite)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Verify with Scam Guard AI", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // List of past reports
        if (reports.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Recent Verification Reports (${reports.size})", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(10.dp))

            reports.forEach { report ->
                val ratingColor = when (report.riskRating) {
                    "HIGH SCAM RISK" -> AlertRed
                    "SUSPICIOUS" -> WarningGold
                    else -> SageGreen
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                    border = BorderStroke(1.dp, ratingColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Query Checked: ", color = ContentGray, fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ratingColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(report.riskRating, color = ratingColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("\"${report.queryText.take(120)}...\"", color = OffWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = ContentGray.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("Forensic Audit Advice:", color = ratingColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(report.analysisResult, color = OffWhite, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
        }

        // Static Security warnings
        Spacer(modifier = Modifier.height(24.dp))
        Text("Major Safe-Migration Security Truths", color = WarningGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(10.dp))

        standardWarnings.forEach { warning ->
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                border = BorderStroke(1.dp, ContentGray.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = "Warn", tint = WarningGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(warning.title, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(warning.desc, color = ContentGray, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
fun SavedReportsTabContent(
    scamReports: List<VerificationReport>,
    cvReports: List<SavedReport>,
    onDeleteScamReport: (Int) -> Unit,
    onDeleteCvReport: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Saved Reports", color = OffWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Review your last scam checks and saved CV analysis reports.", color = ContentGray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(18.dp))

        if (scamReports.isEmpty() && cvReports.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No saved reports yet. Run a scam check or save a CV analysis to get started.", color = ContentGray, fontSize = 14.sp)
            }
            return
        }

        if (scamReports.isNotEmpty()) {
            Text("Saved Scam Reports", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(10.dp))
            scamReports.forEach { report ->
                val ratingColor = when (report.riskRating) {
                    "HIGH SCAM RISK" -> AlertRed
                    "SUSPICIOUS" -> WarningGold
                    else -> SageGreen
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                    border = BorderStroke(1.dp, ratingColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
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
                            IconButton(onClick = { onDeleteScamReport(report.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete scam report", tint = AlertRed)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${report.riskRating} • ${formatSavedReportDate(report.createdDate)}", color = ratingColor, fontSize = 12.sp)
                    }
                }
            }
        }

        if (cvReports.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            Text("Saved CV Reports", color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(10.dp))
            cvReports.forEach { report ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                    border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(report.title.ifBlank { "Saved CV report" }, color = OffWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(report.rating, color = ContentGray, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onDeleteCvReport(report.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete CV report", tint = AlertRed)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(report.summary.takeIf { it.isNotBlank() } ?: "No summary available", color = OffWhite, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Saved ${formatSavedReportDate(report.createdAt)}", color = ContentGray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

private fun formatSavedReportDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
}

data class ScamCategory(val title: String, val desc: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingAuthScreen(
    userProfile: UserProfile?,
    onRegister: (
        email: String,
        pass: String,
        name: String,
        citizen: String,
        lang: String,
        passportNo: String,
        cnic: String,
        mobileNo: String,
        address: String,
        passportPic: String,
        idCardPic: String,
        selfiePic: String,
        degreeOrDiploma: String,
        studiesDetail: String
    ) -> Unit,
    onLogin: (email: String, pass: String) -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(true) }
    var selectedLanguage by remember { mutableStateOf("English") }

    // Form inputs
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var citizenshipInput by remember { mutableStateOf("") }
    var passportNoInput by remember { mutableStateOf("") }
    var cnicInput by remember { mutableStateOf("") }
    var mobileNoInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }
    var degreeOrDiplomaInput by remember { mutableStateOf("") }
    var studiesDetailInput by remember { mutableStateOf("") }

    // Simulated file attachment paths
    var passportPicPath by remember { mutableStateOf("") }
    var idCardPicPath by remember { mutableStateOf("") }
    var selfiePicPath by remember { mutableStateOf("") }

    // Simulated verification code state
    var simulatedCode by remember { mutableStateOf<String?>(null) }
    var verificationCodeFieldInput by remember { mutableStateOf("") }
    var isCodeVerified by remember { mutableStateOf(false) }

    val languages = listOf(
        "English" to "🇬🇧 English",
        "Urdu" to "🇵🇰 اُردو",
        "Hindi" to "🇮🇳 हिन्दी",
        "Arabic" to "🇸🇦 العربية",
        "Bengali" to "🇧🇩 বাংলা",
        "Tagalog" to "🇵🇭 Tagalog",
        "German" to "🇩🇪 Deutsch",
        "Polish" to "🇵🇱 Polski",
        "Dutch" to "🇳🇱 Nederlands",
        "Romanian" to "🇷🇴 Română"
    )

    val translatedWelcome = when (selectedLanguage) {
        "Urdu" -> "Safar AI میں خوش آمدید - آپ کا یورپ کا قابل اعتماد اور محفوظ سفر"
        "Hindi" -> "Safar AI में आपका स्वागत है - यूरोप की आपकी भरोसेमंद और सुरक्षित यात्रा"
        "Arabic" -> "مرحبًا بك في Safar AI - رحلتك الآمنة والموثوقة إلى أوروبا"
        "Bengali" -> "Safar AI-তে স্বাগতম - ইউরোপের আপনার বিশ্বস্ত ও নিরাপদ যাত্রা"
        "Tagalog" -> "Maligayang pagdating sa Safar AI - Ang Iyong Mapagkakatiwalaan at Ligtas na Paglalakbay sa Europa"
        "German" -> "Willkommen bei Safar AI - Ihre vertrauenswürdige und sichere Reise nach Europa"
        "Polish" -> "Witamy w Safar AI - Twoja bezpieczna i zaufana podróż do Europy"
        "Dutch" -> "Welkom bij Safar AI - Uw betrouwbare en veilige reis naar Europa"
        "Romanian" -> "Bun venit la Safar AI - Călătoria ta sigură și de încredere în Europa"
        else -> "Welcome to Safar AI - Your Trusted & Secure Journey to Europe"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCharcoal)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Branding Logo
            Spacer(modifier = Modifier.height(20.dp))
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = "Safar Logo",
                tint = WarningGold,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Safar AI",
                color = OffWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "Regulated Work Permits & Direct Sponsor Match",
                color = WarningGold,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Multilingual Welcome Banner Card
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                border = BorderStroke(1.dp, WarningGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        translatedWelcome,
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SageGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, "Shield", tint = SageGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("100% SECURE VISA SPONSOR SYSTEM", color = SageGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Language Selection Chips
            Text(
                "SELECT YOUR INTERFACE LANGUAGE / اپنی زبان منتخب کریں",
                color = ContentGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { (key, display) ->
                    val isSelected = selectedLanguage == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedLanguage = key },
                        label = { Text(display, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WarningGold,
                            selectedLabelColor = Color(0xFF1E1E1E),
                            containerColor = WarmMediumGray,
                            labelColor = OffWhite
                        ),
                        border = BorderStroke(1.dp, if (isSelected) WarningGold else ContentGray.copy(alpha = 0.15f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Auth Input Fields Container Card
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmMediumGray),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (isSignUpMode) "REGISTER SECURE RECRUIT PROFILE" else "SIGN IN TO SAFAR SECURE PORTAL",
                        color = OffWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Email Address field (Mandatory)
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = ContentGray) },
                        textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_email"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceBlue,
                            unfocusedBorderColor = DarkSelection,
                            focusedLabelColor = IceBlue,
                            unfocusedLabelColor = ContentGray
                        ),
                        singleLine = true
                    )

                    // Simulated verification section
                    if (isSignUpMode && emailInput.contains("@")) {
                        if (simulatedCode == null) {
                            Button(
                                onClick = {
                                    // Generate a mock code e.g. 5291
                                    simulatedCode = "5291"
                                    isCodeVerified = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IceBlue.copy(alpha = 0.2f)),
                                border = BorderStroke(1.dp, IceBlue),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).height(38.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, "Code Pin", tint = IceBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("🔑 Request Email Verification Code", color = IceBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // Code has been issued, prompt verification
                            Card(
                                colors = CardDefaults.cardColors(containerColor = DarkCharcoal.copy(alpha = 0.4f)),
                                border = BorderStroke(1.dp, if (isCodeVerified) SageGreen else WarningGold.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "Simulated Verification Code: [ 5291 ] sent to $emailInput",
                                        color = WarningGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = verificationCodeFieldInput,
                                            onValueChange = { 
                                                verificationCodeFieldInput = it
                                                if (it.trim() == "5291") {
                                                    isCodeVerified = true
                                                }
                                            },
                                            placeholder = { Text("Enter 4-Digit PIN", color = ContentGray, fontSize = 12.sp) },
                                            textStyle = TextStyle(color = OffWhite, fontSize = 13.sp),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = if (isCodeVerified) SageGreen else WarningGold,
                                                unfocusedBorderColor = DarkSelection
                                            )
                                        )
                                        
                                        if (isCodeVerified) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.VerifiedUser, "Check", tint = SageGreen, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("VERIFIED", color = SageGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { verificationCodeFieldInput = ""; simulatedCode = "5291" }
                                            ) {
                                                Text("Reset", color = WarningGold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Password field (Mandatory)
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Secure Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = ContentGray) },
                        textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IceBlue,
                            unfocusedBorderColor = DarkSelection,
                            focusedLabelColor = IceBlue,
                            unfocusedLabelColor = ContentGray
                        ),
                        singleLine = true
                    )

                    // Sign-up Specific Fields
                    if (isSignUpMode) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Full Legal Passport Name") },
                            leadingIcon = { Icon(Icons.Default.Badge, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_name"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = citizenshipInput,
                            onValueChange = { citizenshipInput = it },
                            label = { Text("Nationality / Passport Citizenship") },
                            leadingIcon = { Icon(Icons.Default.Flag, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_citizenship"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        // Passport Number field
                        OutlinedTextField(
                            value = passportNoInput,
                            onValueChange = { passportNoInput = it },
                            label = { Text("Passport Number") },
                            leadingIcon = { Icon(Icons.Default.Info, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_passport_no"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        // CNIC / National ID field
                        OutlinedTextField(
                            value = cnicInput,
                            onValueChange = { cnicInput = it },
                            label = { Text("CNIC / National ID Number") },
                            leadingIcon = { Icon(Icons.Default.Info, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_cnic_no"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        // Mobile Phone number field
                        OutlinedTextField(
                            value = mobileNoInput,
                            onValueChange = { mobileNoInput = it },
                            label = { Text("Mobile Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Call, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_mobile_no"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        // Address field
                        OutlinedTextField(
                            value = addressInput,
                            onValueChange = { addressInput = it },
                            label = { Text("Permanent Physical Address") },
                            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_address"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        // Academic degrees & diplomas ("wich degree or diploma he or she have")
                        Text(
                            "🎓 ACADEMIC BACKGROUND FOR AI CV",
                            color = WarningGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp).align(Alignment.Start)
                        )

                        OutlinedTextField(
                            value = degreeOrDiplomaInput,
                            onValueChange = { degreeOrDiplomaInput = it },
                            label = { Text("Degree or Vocational Diploma Title") },
                            placeholder = { Text("e.g., Heavy Duty Truck Driver License / Diploma in Caregiving / BS Nursing") },
                            leadingIcon = { Icon(Icons.Default.Star, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_degree"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = studiesDetailInput,
                            onValueChange = { studiesDetailInput = it },
                            label = { Text("Studies focus & tools learned") },
                            placeholder = { Text("e.g. studied hydraulics, engine electronics, elder nursing care, ledger analysis") },
                            leadingIcon = { Icon(Icons.Default.MenuBook, null, tint = ContentGray) },
                            textStyle = TextStyle(color = OffWhite, fontSize = 14.sp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("auth_studies"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = IceBlue,
                                unfocusedBorderColor = DarkSelection,
                                focusedLabelColor = IceBlue,
                                unfocusedLabelColor = ContentGray
                            ),
                            singleLine = false
                        )

                        // Document Uploader Simulator
                        Text(
                            "📎 IDENTIFICATION ATTACHMENTS (MANDATORY FOR EUROPE)",
                            color = WarningGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 10.dp).align(Alignment.Start)
                        )

                        // Passport copy picker UI
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("A. Passport Information Page", color = OffWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (passportPicPath.isEmpty()) "No file uploaded..." else "✓ ${passportPicPath}", color = if (passportPicPath.isEmpty()) ContentGray else SageGreen, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { passportPicPath = "scanned_passport_${nameInput.replace(" ", "_").lowercase().ifEmpty { "user" }}.jpg" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (passportPicPath.isEmpty()) IceBlue else SageGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, null, tint = Color(0xFF1E1E1E), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Upload", color = Color(0xFF1E1E1E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // ID Card pic picker UI
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("B. National ID Card / CNIC", color = OffWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (idCardPicPath.isEmpty()) "No file uploaded..." else "✓ ${idCardPicPath}", color = if (idCardPicPath.isEmpty()) ContentGray else SageGreen, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { idCardPicPath = "national_identity_card_cnic.png" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (idCardPicPath.isEmpty()) IceBlue else SageGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, null, tint = Color(0xFF1E1E1E), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Upload", color = Color(0xFF1E1E1E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Selfie image picker UI
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("C. Face Bio-Selfie Image", color = OffWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (selfiePicPath.isEmpty()) "No selfie taken..." else "✓ ${selfiePicPath}", color = if (selfiePicPath.isEmpty()) ContentGray else SageGreen, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { selfiePicPath = "biometric_live_selfie.jpg" },
                                colors = ButtonDefaults.buttonColors(containerColor = if (selfiePicPath.isEmpty()) IceBlue else SageGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Camera, null, tint = Color(0xFF1E1E1E), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Take Photo", color = Color(0xFF1E1E1E), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Main Action Submit Button
                    Button(
                        onClick = {
                            if (emailInput.isBlank() || passwordInput.isBlank()) {
                                return@Button
                            }
                            if (isSignUpMode) {
                                // Double check if verification passcode simulates
                                if (simulatedCode != null && !isCodeVerified) {
                                    return@Button
                                }
                                onRegister(
                                    emailInput.trim(),
                                    passwordInput,
                                    nameInput.trim().ifEmpty { emailInput.substringBefore("@") },
                                    citizenshipInput.trim().ifEmpty { "International" },
                                    selectedLanguage,
                                    passportNoInput.trim().ifEmpty { "Unspecified" },
                                    cnicInput.trim().ifEmpty { "Unspecified" },
                                    mobileNoInput.trim().ifEmpty { "Unspecified" },
                                    addressInput.trim().ifEmpty { "Unspecified" },
                                    passportPicPath.ifEmpty { "unuploaded_passport.jpg" },
                                    idCardPicPath.ifEmpty { "unuploaded_id.png" },
                                    selfiePicPath.ifEmpty { "unuploaded_selfie.jpg" },
                                    degreeOrDiplomaInput.trim().ifEmpty { "General Technical Background" },
                                    studiesDetailInput.trim().ifEmpty { "Vocational Training" }
                                )
                            } else {
                                onLogin(emailInput.trim(), passwordInput)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSignUpMode && emailInput.contains("@") && simulatedCode != null && !isCodeVerified) WarningGold.copy(alpha = 0.44f) else WarningGold
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_submit_btn"),
                        enabled = !isSignUpMode || !emailInput.contains("@") || simulatedCode == null || isCodeVerified
                    ) {
                        Icon(
                            imageVector = if (isSignUpMode) Icons.Default.HowToReg else Icons.Default.Login,
                            contentDescription = "Submit",
                            tint = Color(0xFF1E1E1E)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isSignUpMode) {
                                if (emailInput.contains("@") && simulatedCode != null && !isCodeVerified) {
                                    "Please Verify Email Code First"
                                } else {
                                    "Create Account & Start Travel Journey"
                                }
                            } else {
                                "Sign In with Safar Secure Account"
                            },
                            color = Color(0xFF1E1E1E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mode Toggle Button
                    TextButton(
                        onClick = { isSignUpMode = !isSignUpMode }
                    ) {
                        Text(
                            if (isSignUpMode) "Already have a verified account? Sign In" else "New to Safar AI? Create Free Account",
                            color = IceBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // GSD Secure Stamp Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Lock, "Lock Icon", tint = ContentGray.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Safar AI Schengen Gateways are protected by standard digital encryption. No processing fees charged.",
                    color = ContentGray.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
