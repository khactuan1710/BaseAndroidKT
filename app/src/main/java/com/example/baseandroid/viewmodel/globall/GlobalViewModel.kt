package com.example.baseandroid.viewmodel.globall

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.baseandroid.database.repository.ManagerRepositoryImpl
import com.example.baseandroid.model.reponse.CheckDeepLinkResponse
import com.example.baseandroid.model.reponse.LoginResponse
import com.example.baseandroid.model.reponse.UserResponse
import org.koin.java.KoinJavaComponent.inject

class GlobalViewModel(application: Application) : AndroidViewModel(application) {

    val database: ManagerRepositoryImpl by inject<ManagerRepositoryImpl>(ManagerRepositoryImpl::class.java)

    /** User information */
    var userInformation = MutableLiveData<UserResponse>()

    var userLogin: LoginResponse? = null

    var reloadBalance = MutableLiveData(false)

    var userRegisterLiveData = MutableLiveData(false)

    var checkDeepLinkByDeviceId: CheckDeepLinkResponse? = null

    fun cleanData() {
        userRegisterLiveData.postValue(false)
        userInformation.postValue(UserResponse())
    }
}