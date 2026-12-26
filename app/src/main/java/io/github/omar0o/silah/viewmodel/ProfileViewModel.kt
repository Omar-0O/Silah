package io.github.omar0o.silah.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.util.SilaLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userPhotoStorage: UserPhotoStorage
) : ViewModel() {

    val userName = MutableStateFlow("")
    val userGender = MutableStateFlow("male")
    val userAvatarId = MutableStateFlow("avatar_01")
    val userPhotoPath = MutableStateFlow<String?>(null)
    val userPhotoTimestamp = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { p ->
                userName.value = p.userName
                userGender.value = p.userGender
                userAvatarId.value = p.userAvatarId
                userPhotoPath.value = p.userPhotoPath
                userPhotoTimestamp.value = p.userPhotoTimestamp
            }
        }
    }

    fun saveUserProfile(name: String, gender: String) {
        userName.value = name
        userGender.value = gender
        viewModelScope.launch { userPreferencesRepository.setUserProfile(name, gender) }
    }

    fun saveUserAvatar(avatarId: String) {
        userAvatarId.value = avatarId
        viewModelScope.launch { userPreferencesRepository.setUserAvatarId(avatarId) }
    }

    fun setUserPhoto(sourceUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val saved = userPhotoStorage.saveUserPhoto(sourceUri) ?: return@launch
                val (path, ts) = saved
                userPhotoPath.value = path
                userPhotoTimestamp.value = ts
                userPreferencesRepository.setUserPhoto(path, ts)
            } catch (e: Exception) {
                SilaLogger.e("ProfileViewModel", "Failed to save user photo from Uri", e)
            }
        }
    }

    fun setUserPhotoFromFile(file: File) {
        val ts = System.currentTimeMillis()
        userPhotoPath.value = file.absolutePath
        userPhotoTimestamp.value = ts
        viewModelScope.launch { userPreferencesRepository.setUserPhoto(file.absolutePath, ts) }
    }

    fun removeUserPhoto() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                userPhotoStorage.deleteUserPhoto(userPhotoPath.value)
                val ts = System.currentTimeMillis()
                userPhotoPath.value = null
                userPhotoTimestamp.value = ts
                userAvatarId.value = "avatar_01"
                userPreferencesRepository.setUserPhoto(null, ts)
                userPreferencesRepository.setUserAvatarId("avatar_01")
            } catch (e: Exception) {
                SilaLogger.e("ProfileViewModel", "Failed to remove user photo", e)
            }
        }
    }
}
