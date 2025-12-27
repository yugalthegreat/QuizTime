package com.example.quiztime.domain.repository

import com.example.quiztime.domain.model.IssueReport
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

interface IssueReportRepository {

    suspend fun insertIssueReport(report: IssueReport): AppResult<Unit, DataError>
}