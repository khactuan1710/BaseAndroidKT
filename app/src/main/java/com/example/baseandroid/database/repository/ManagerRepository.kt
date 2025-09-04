package com.example.baseandroid.database.repository

import com.example.baseandroid.model.database.UserLogin

interface ManagerRepository {
    suspend fun insertUserLogin(userLogin: UserLogin)
    suspend fun getUserLastLogin(): UserLogin?

}