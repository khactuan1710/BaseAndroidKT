package com.example.baseandroid.di

import com.example.baseandroid.database.ManagerDatabase
import com.example.baseandroid.database.repository.ManagerRepositoryImpl
import com.example.baseandroid.viewmodel.globall.GlobalViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val appModule = module {
    single { ManagerDatabase.getInstance(androidApplication()) }
    single { ManagerRepositoryImpl(get()) as ManagerRepositoryImpl }
    single { GlobalViewModel(androidApplication()) }
}