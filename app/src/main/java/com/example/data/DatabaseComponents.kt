package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val citizenship: String = "",
    val targetCountry: String = "",
    val targetJobTitle: String = "",
    val cvContent: String = "",
    val optimizedCv: String = "",
    val coverLetter: String = "",
    val checkedDocumentsJson: String = "[]", // Track which required documents the user already has (Passport, Degree, PCC, etc.)
    val isPremium: Boolean = false,
    val appliedJobIdsJson: String = "[]", // Keeps track of applied job IDs
    val selectedField: String = "All", // User needs category: Nurse, Accountant, IT Specialist, etc.
    val isLoggedIn: Boolean = false,
    val registeredEmail: String = "",
    val registeredPassword: String = "",
    val preferredLanguage: String = "English",
    val passportNo: String = "",
    val cnic: String = "",
    val mobileNo: String = "",
    val address: String = "",
    val passportPic: String = "",
    val idCardPic: String = "",
    val selfiePic: String = "",
    val degreeOrDiploma: String = "",
    val studiesDetail: String = ""
)

@Entity(tableName = "saved_jobs")
data class SavedJob(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val location: String, // e.g., Germany, Poland, Romania, etc.
    val isVerifiedSponsor: Boolean,
    val isScamRisk: Boolean,
    val scamRiskLevel: String, // "None", "Low", "Medium", "High (SCAM ALERT)"
    val workPermitDetails: String,
    val description: String,
    val requirements: String,
    val websiteOrContact: String = "",
    val addedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "verification_reports")
data class VerificationReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val queryText: String = "",
    val analysisResult: String = "",
    val riskRating: String = "",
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
    val recruiterLicenseNumber: String = "",
    val score: Int = 0,
    val redFlagsJson: String = "[]",
    val recommendation: String = "",
    val createdDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_reports")
data class SavedReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String = "CV_ANALYSIS",
    val title: String = "",
    val rating: String = "",
    val summary: String = "",
    val fullJsonData: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "interview_preps")
data class InterviewPrep(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jobTitle: String,
    val question: String,
    val bestAnswer: String,
    val notes: String = ""
)

// --- DAO Definitions ---

@Dao
interface AppDao {
    // User Profile
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // Saved/Verified Jobs
    @Query("SELECT * FROM saved_jobs ORDER BY addedTime DESC")
    fun getSavedJobs(): Flow<List<SavedJob>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: SavedJob)

    @Query("DELETE FROM saved_jobs WHERE id = :jobId")
    suspend fun deleteJobById(jobId: Int)

    // Verification Reports (Scam Checker)
    @Query("SELECT * FROM verification_reports ORDER BY createdDate DESC")
    fun getVerificationReports(): Flow<List<VerificationReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: VerificationReport)

    @Query("DELETE FROM verification_reports WHERE id = :reportId")
    suspend fun deleteReportById(reportId: Int)

    // Local Saved CV and report records
    @Query("SELECT * FROM saved_reports ORDER BY createdAt DESC")
    fun getSavedReports(): Flow<List<SavedReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedReport(report: SavedReport)

    @Query("DELETE FROM saved_reports WHERE id = :reportId")
    suspend fun deleteSavedReportById(reportId: Int)

    // Interview Prep Study Material
    @Query("SELECT * FROM interview_preps ORDER BY id DESC")
    fun getInterviewPreps(): Flow<List<InterviewPrep>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterviewPrep(prep: InterviewPrep)

    @Query("DELETE FROM interview_preps")
    suspend fun clearInterviewPreps()
}

// --- Room Database Class ---

@Database(
    entities = [UserProfile::class, SavedJob::class, VerificationReport::class, SavedReport::class, InterviewPrep::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eurojob_guard_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
