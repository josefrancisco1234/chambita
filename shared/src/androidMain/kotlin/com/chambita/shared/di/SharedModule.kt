package com.chambita.shared.di

import com.chambita.shared.data.remote.FirebaseAuthRepository
import com.chambita.shared.data.remote.FirestoreChambaRepository
import com.chambita.shared.data.repository.AuthRepository
import com.chambita.shared.data.repository.ChambaRepository
import com.chambita.shared.presentation.AuthViewModel
import com.chambita.shared.presentation.ChambasViewModel
import com.chambita.shared.presentation.PublicarViewModel
import org.koin.dsl.module

val sharedModule = module {
    // Repositorios
    single<AuthRepository>  { FirebaseAuthRepository() }
    single<ChambaRepository> { FirestoreChambaRepository() }

    // ViewModels
    factory { AuthViewModel(get()) }
    factory { ChambasViewModel(get()) }
    factory { PublicarViewModel(get()) }
}
