package com.example.quiztime.data.repository

import com.example.quiztime.data.mapper.toIssueReportDto
import com.example.quiztime.data.remote.RemoteQuizDataSource
import com.example.quiztime.domain.model.IssueReport
import com.example.quiztime.domain.repository.IssueReportRepository
import com.example.quiztime.domain.util.AppResult
import com.example.quiztime.domain.util.DataError

class IssueReportRepositoryImpl(
    private val remoteQuizDataSource: RemoteQuizDataSource
) : IssueReportRepository {

    override suspend fun insertIssueReport(report: IssueReport): AppResult<Unit, DataError> {
        val reportDto = report.toIssueReportDto()
        return remoteQuizDataSource.insertIssueReport(reportDto)
    }
}