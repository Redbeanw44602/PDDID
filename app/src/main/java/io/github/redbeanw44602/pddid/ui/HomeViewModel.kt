package io.github.redbeanw44602.pddid.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import io.github.redbeanw44602.pddid.data.CodeType
import io.github.redbeanw44602.pddid.data.IDCode
import io.github.redbeanw44602.pddid.util.fetchIdentificationCode
import io.github.redbeanw44602.pddid.util.getAccessToken
import io.github.redbeanw44602.pddid.util.purgeCookies

import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

sealed class HomeState {
    object NotLoggedIn : HomeState()
    object LoggedIn : HomeState()
    object FetchingCode : HomeState()
    object GeneratingImage : HomeState()
    object CodeReady : HomeState()
    data class Error(val message: String) : HomeState()
}

class HomeViewModel : ViewModel() {

    var uiState by mutableStateOf<HomeState>(HomeState.NotLoggedIn)
        private set

    var codeInstance: IDCode? = null
        private set

    var codeType by mutableStateOf(CodeType.QR_CODE)
        private set

    var imageBitmap by mutableStateOf<ImageBitmap?>(null)
        private set

    val imageWidth: Int get() = if (codeType == CodeType.QR_CODE) 512 else 300
    val imageHeight: Int get() = if (codeType == CodeType.QR_CODE) 512 else 100

    init {
        getAccessToken()?.let {
            login()
        }
    }

    fun toggleCodeType() {
        codeType = if (codeType == CodeType.QR_CODE) CodeType.BAR_CODE else CodeType.QR_CODE
        if (uiState is HomeState.CodeReady) {
            refreshImage()
        }
    }

    fun expiryTimeStr(): String? {
        return codeInstance?.expiryTime?.format(
            DateTimeFormatter.ofPattern("HH:mm")
        )
    }

    fun login() {
        uiState = HomeState.LoggedIn
        refetchCode()
    }

    fun logout() {
        purgeCookies()
        uiState = HomeState.NotLoggedIn
    }

    fun refetchCode() {
        viewModelScope.launch {
            uiState = HomeState.FetchingCode
            try {
                codeInstance = fetchIdentificationCode()
                refreshImage()
            } catch (e: Exception) {
                uiState = HomeState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun refreshImage() {
        viewModelScope.launch {
            codeInstance?.let {
                uiState = HomeState.GeneratingImage
                try {
                    imageBitmap = it.generateImage(codeType, imageWidth, imageHeight).asImageBitmap()
                    uiState = HomeState.CodeReady
                } catch (e: Exception) {
                    uiState = HomeState.Error(e.message ?: "Unknown error")
                }
            }
        }
    }

}