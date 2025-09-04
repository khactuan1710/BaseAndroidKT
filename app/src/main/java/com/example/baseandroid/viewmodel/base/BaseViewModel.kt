package com.example.baseandroid.viewmodel.base

import android.app.Application
import android.text.TextUtils
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.baseandroid.MySignManager
import com.example.baseandroid.R
import com.example.baseandroid.api.ApiHelper
import com.example.baseandroid.api.Resource
import com.example.baseandroid.config.ApiErrorAction
import com.example.baseandroid.config.Constants
import com.example.baseandroid.database.repository.ManagerRepositoryImpl
import com.example.baseandroid.dialog.showDialogNotify
import com.example.baseandroid.model.database.UserLogin
import com.example.baseandroid.model.reponse.BaseResponse
import com.example.baseandroid.utils.NetworkUtils
import com.example.baseandroid.utils.Toast
import com.example.baseandroid.utils.listTimeout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.inject


open class BaseViewModel(application: Application) : AndroidViewModel(application) {

    val database: ManagerRepositoryImpl by inject<ManagerRepositoryImpl>(ManagerRepositoryImpl::class.java)
    var isLoading = MutableLiveData<Boolean>(null)
    var apiHelper = ApiHelper()

    /**
     *  Handle error to show message
     *  @param message: content toast
     * */
    fun showErrorDefault(
        message: String? = null,
        errorCode: String? = null,
        apiErrorAction: ApiErrorAction = ApiErrorAction.SHOW_TOAST
    ) {
        viewModelScope.launch(Dispatchers.Main) {
            val currentActivity = MySignManager.instance().currentActivity ?: return@launch
            if (apiErrorAction == ApiErrorAction.SHOW_POPUP) {

                var icon = R.drawable.ic_launcher_background
                if (errorCode == "ERROR_NOT_FOUND_INFO_SIGN") {
                    icon = R.drawable.ic_launcher_background
                }
                currentActivity.showDialogNotify(
                    icon = icon,
                    message = if (TextUtils.isEmpty(message)) {
                        currentActivity.getString(R.string.ca_error_fail_default)
                    } else {
                        message ?: ""
                    },
                    positiveText = R.string.ca_close
                )
            } else if (apiErrorAction == ApiErrorAction.SHOW_TOAST) {
                Toast.showToastShort(
                    currentActivity,
                    if (TextUtils.isEmpty(message)) {
                        currentActivity.getString(R.string.ca_name_app)
                    } else {
                        message
                    }
                )
            }
        }
    }

    /**
     *  Handle response from api. Allow show message error default
     *  @param resource:                result from api
     *  @param apiErrorAction:   = action show message error from api (response code == 200 && !data.success)
     *  @return:                        Data if success (response code == 200 && data.success)
     * */
    fun <T : Any> resourceWithErrorDefault(
        resource: Resource<T>,
        apiErrorAction: ApiErrorAction = ApiErrorAction.SHOW_TOAST,
        closeViewLoading: Boolean = true,
        resourceError: (Resource.Error) -> Boolean = { false },
        showDialogResourceSuccess: (Resource.Success<T>) -> Boolean = { false },
        resourceSuccess: (Resource.Success<T>) -> Unit,
    ) {
        if (closeViewLoading) {
            isLoading.postValue(false)
        }
        when (resource) {
            is Resource.Success -> {
                if (!showDialogResourceSuccess.invoke(resource)) {
                    if (resource.data is BaseResponse<*> && !resource.data.success) {
                        showErrorDefault(
                            message = resource.data.message,
                            errorCode = resource.data.code,
                            apiErrorAction = apiErrorAction
                        )
                    } else if (resource.data is BaseResponse<*> && !resource.data.success) {
                        showErrorDefault(
                            message = resource.data.message,
                            errorCode = resource.data.code,
                            apiErrorAction = apiErrorAction
                        )
                    }
                }
                resourceSuccess.invoke(resource)
            }

            is Resource.Error -> {
                MySignManager.instance().currentActivity?.let {
                    if (!NetworkUtils.isNetworkConnected(it)) {
                        it.showDialogNotify(
                            title = R.string.ca_app_name,
                            message = it.getString(R.string.ca_not_network_connect),
                            positiveText = R.string.ca_app_name
                        )
                        return
                    }
                }
                if (resource.exception.responseCode == Constants.ErrorCode.TOKEN_MY_SIGN_INVALID) {
                    MySignManager.instance().currentActivity?.logout()
                    return
                }
                when (resource.exception.responseMessage) {
                    Constants.MSErrorCode.SESSION_EXPIRED -> {
                        MySignManager.instance().currentActivity?.let {
                            showErrorDefault(
                                message = it.getString(R.string.ca_error_token_valid),
                                apiErrorAction = ApiErrorAction.SHOW_TOAST
                            )
                            it.logout()
                        }
                    }

                    Constants.MSErrorCode.DEVICE_OTHER_LOGIN -> {
                        MySignManager.instance().currentActivity?.let { activity ->
                            activity.showDialogNotify(
                                message = activity.getString(R.string.ca_error_other_login),
                                icon = R.drawable.ca_ic_error,
                                positiveText = R.string.ca_close,
                                dismissListener = {
                                    activity.logout()
                                }
                            )
                        }
                    }

                    else -> {
                        if (resource.exception.responseCode == Constants.ErrorCode.TOKEN_MY_SIGN_INVALID) {
                            MySignManager.instance().currentActivity?.logout()
                        } else if (apiErrorAction != ApiErrorAction.NONE) {
                            if (resourceError.invoke(resource)) return
                            MySignManager.instance().currentActivity?.let {
                                val isHandleError =
                                    listTimeout.contains(resource.exception.exceptionName)
                                if (isHandleError) {
                                    it.showDialogNotify(
                                        message = it.getString(R.string.ca_error_fail_default),
                                        icon = R.drawable.ca_ic_error,
                                        positiveText = R.string.ca_close,
                                    )
                                    return
                                }
                            }
                            showErrorDefault(
                                message = resource.exception.responseMessage,
                                apiErrorAction = apiErrorAction
                            )
                        }
                    }
                }
            }
        }
    }

    fun getLastUserLogin(success: (UserLogin?) -> Unit) {
        viewModelScope.launch(Dispatchers.Main) {
            val userLogin = database.getUserLastLogin()
            success(userLogin)
        }
    }

}