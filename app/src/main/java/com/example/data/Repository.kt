package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AppRepository(private val appDao: AppDao) {

    val userProfile: Flow<UserProfile?> = appDao.getUserProfile()
    val savedJobs: Flow<List<SavedJob>> = appDao.getSavedJobs()
    val verificationReports: Flow<List<VerificationReport>> = appDao.getVerificationReports()
    val savedReports: Flow<List<SavedReport>> = appDao.getSavedReports()
    val interviewPreps: Flow<List<InterviewPrep>> = appDao.getInterviewPreps()

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        appDao.insertUserProfile(profile)
    }

    suspend fun saveJob(job: SavedJob) = withContext(Dispatchers.IO) {
        appDao.insertJob(job)
    }

    suspend fun deleteJob(jobId: Int) = withContext(Dispatchers.IO) {
        appDao.deleteJobById(jobId)
    }

    suspend fun saveVerificationReport(report: VerificationReport) = withContext(Dispatchers.IO) {
        appDao.insertReport(report)
    }

    suspend fun saveReport(report: SavedReport) = withContext(Dispatchers.IO) {
        appDao.insertSavedReport(report)
    }

    suspend fun deleteReport(reportId: Int) = withContext(Dispatchers.IO) {
        appDao.deleteReportById(reportId)
    }

    suspend fun deleteSavedReport(reportId: Int) = withContext(Dispatchers.IO) {
        appDao.deleteSavedReportById(reportId)
    }

    suspend fun saveInterviewPrep(prep: InterviewPrep) = withContext(Dispatchers.IO) {
        appDao.insertInterviewPrep(prep)
    }

    suspend fun clearInterviewPreps() = withContext(Dispatchers.IO) {
        appDao.clearInterviewPreps()
    }
}
