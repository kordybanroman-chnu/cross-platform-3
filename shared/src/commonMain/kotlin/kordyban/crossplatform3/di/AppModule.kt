package kordyban.crossplatform3.di

import kordyban.crossplatform3.domain.CreateNoteUseCase
import kordyban.crossplatform3.domain.DeleteNoteUseCase
import kordyban.crossplatform3.domain.GetNotesUseCase
import kordyban.crossplatform3.domain.UpdateNoteUseCase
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
  factory { GetNotesUseCase(get()) }
  factory { CreateNoteUseCase(get()) }
  factory { UpdateNoteUseCase(get()) }
  factory { DeleteNoteUseCase(get()) }
  factory { MainViewModel(get(), get(), get(), get()) }
}
