package com.example.baseandroid.database.repository

import com.example.baseandroid.database.ManagerDatabase
import com.example.baseandroid.model.database.UserLogin

class ManagerRepositoryImpl(
    private val managerDatabase: ManagerDatabase
) : ManagerRepository {

    /**
     * Save data user login
     * */
    override suspend fun insertUserLogin(userLogin: UserLogin) {
        managerDatabase.launcherDao().insertUserLogin(userLogin)
    }


    /**
     * get user last login
     * */
    override suspend fun getUserLastLogin(): UserLogin?{
        return managerDatabase.launcherDao().getUserLastLogin()
    }


}