package com.nhapp.app.di

import com.nhapp.app.data.repository.AuthRepository
import com.nhapp.app.data.repository.ChatRepository
import com.nhapp.app.data.repository.UserRepository
import com.nhapp.app.ui.viewmodel.AuthViewModel
import com.nhapp.app.ui.viewmodel.ChatListViewModel
import com.nhapp.app.ui.viewmodel.ChatViewModel
import com.nhapp.app.ui.viewmodel.ProfileViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single {
        createSupabaseClient(
            supabaseUrl = "https://tdjzpewelpiadyhygafi.supabase.co",
            supabaseKey = "sb_publishable_Qnf4XNh-IFbxp0U4EWz8SQ_VQRWLjCG"
        ) {
            install(Auth) {}
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    }
    
    single { get<SupabaseClient>().auth }
    single { get<SupabaseClient>().postgrest }
    single { get<SupabaseClient>().realtime }
    single { get<SupabaseClient>().storage }

    // Repositories
    single { AuthRepository(get()) }
    single { ChatRepository(get(), get()) }
    single { UserRepository(get(), get()) }

    // ViewModels
    viewModel { AuthViewModel(get(), get()) }
    viewModel { ChatListViewModel(get(), get()) }
    viewModel { ChatViewModel(get(), get()) }
    viewModel { ProfileViewModel(get()) }
}
