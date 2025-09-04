package com.example.baseandroid.model.database

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "user_login")
data class UserLogin(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    var userId: String,
    @ColumnInfo("phone")
    var phone: String? = "",
    @ColumnInfo("email")
    var email: String? = "",
    @ColumnInfo("custType")
    var customerType: Int? = -1,
    @ColumnInfo("address")
    var address: String? = "",
    @ColumnInfo("name")
    var name: String? = "",
    @ColumnInfo("tin")
    var tin: String? = "",
    @ColumnInfo("idNo")
    var idNo: String? = "",
    @ColumnInfo("avatar")
    var avatar: String? = "",
    @ColumnInfo("last_update")
    var lastUpdate: Long = System.currentTimeMillis()
)