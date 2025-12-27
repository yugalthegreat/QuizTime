package com.example.quiztime.di

import com.example.quiztime.data.local.DataStoreFactory
import com.example.quiztime.data.local.DatabaseFactory
import com.example.quiztime.data.local.QuizDatabase
import com.example.quiztime.data.remote.HttpClientFactory
import com.example.quiztime.data.remote.KtorRemoteQuizDataSource
import com.example.quiztime.data.remote.RemoteQuizDataSource
import com.example.quiztime.data.repository.IssueReportRepositoryImpl
import com.example.quiztime.data.repository.QuizQuestionRepositoryImpl
import com.example.quiztime.data.repository.QuizTopicRepositoryImpl
import com.example.quiztime.data.repository.UserPreferencesRepositoryImpl
import com.example.quiztime.domain.repository.IssueReportRepository
import com.example.quiztime.domain.repository.QuizQuestionRepository
import com.example.quiztime.domain.repository.QuizTopicRepository
import com.example.quiztime.domain.repository.UserPreferencesRepository
import com.example.quiztime.presentation.dashboard.DashboardViewModel
import com.example.quiztime.presentation.issue_report.IssueReportViewModel
import com.example.quiztime.presentation.quiz.QuizViewModel
import com.example.quiztime.presentation.result.ResultViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val koinModule = module {

    //Remote database
    single { HttpClientFactory.create() }
    singleOf(::KtorRemoteQuizDataSource).bind<RemoteQuizDataSource>()

    //Local database
    single { DataStoreFactory.create(get()) }
    single { DatabaseFactory.create(get()) }
    single { get<QuizDatabase>().quizTopicDao() }
    single { get<QuizDatabase>().quizQuestionDao() }
    single { get<QuizDatabase>().userAnswerDao() }

    //Repository
    singleOf(::QuizQuestionRepositoryImpl).bind<QuizQuestionRepository>()
    singleOf(::QuizTopicRepositoryImpl).bind<QuizTopicRepository>()
    singleOf(::IssueReportRepositoryImpl).bind<IssueReportRepository>()
    singleOf(::UserPreferencesRepositoryImpl).bind<UserPreferencesRepository>()

    //ViewModel
    viewModelOf(::QuizViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::ResultViewModel)
    viewModelOf(::IssueReportViewModel)

}

//Hum neeche waale tareeke se bhi Module bana sakte hai.. lekin ye old method hai

/*
val koinModule = module {

single<QuizQuestionRepository> {
          QuizQuestionRepositoryImpl()
      }
      viewModel {
          QuizViewModel(questionRepository = get())
      }

single<QuizTopicRepository> {
         QuizTopicRepositoryImpl()
     }
     viewModel {
         DashboardViewModel(topicRepository = get())
     }

} */
