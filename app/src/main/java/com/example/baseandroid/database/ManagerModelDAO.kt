package com.example.baseandroid.database

import androidx.room.*
import com.example.baseandroid.model.database.UserLogin

@Dao
interface ManagerModelDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUserLogin(userLogin: UserLogin)

    @Query("SELECT * FROM user_login ORDER BY last_update DESC limit 1")
    fun getUserLastLogin(): UserLogin?

}