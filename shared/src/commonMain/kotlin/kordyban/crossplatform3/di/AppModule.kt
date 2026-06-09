package kordyban.crossplatform3.di

import kordyban.crossplatform3.network.ApiService
import kordyban.crossplatform3.network.ApiServiceImpl
import kordyban.crossplatform3.network.NoteRepository
import kordyban.crossplatform3.network.NoteRepositoryImpl
import kordyban.crossplatform3.network.createHttpClient
import kordyban.crossplatform3.viewmodel.MainViewModel
import org.koin.dsl.module

val appModule = module {
  single { createHttpClient() }
  single<ApiService> { ApiServiceImpl(get()) }
  single<NoteRepository> { NoteRepositoryImpl(get()) }
  factory { MainViewModel(get()) }
}