package com.mahdidavar.expensesmanagement.feature.profile.presentation.viewModel

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahdidavar.expensesmanagement.data.local.database.entity.Gender
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import com.mahdidavar.expensesmanagement.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    private var currentUserId: Int? = null

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var birthday by mutableStateOf("")
        private set

    var gender by mutableStateOf(Gender.NotChoose)
        private set

    var isUpdating by mutableStateOf(false)
        private set

    var isUpdatingAvatar by mutableStateOf(false)
        private set

    private val _updateError = MutableSharedFlow<String>()
    val updateError = _updateError.asSharedFlow()


    private val _avatarUpdateResult = MutableSharedFlow<Boolean>()
    val avatarUpdateResult = _avatarUpdateResult.asSharedFlow()
    private val _message = MutableSharedFlow<String>()
    val message: SharedFlow<String> = _message
    private val _success = MutableSharedFlow<Boolean>()
    val success = _success.asSharedFlow()

    fun onUsernameChange(value: String) {
        username = value
    }

    fun onEmailChange(value: String) {
        email = value
    }

    fun onPhoneChange(value: String) {
        phone = value.filter { it.isDigit() }
    }

    fun onBirthdayChange(value: String) {
        birthday = value
    }

    fun onGenderChange(value: Gender) {
        gender = value
    }

    fun submitUpdate() {
        val userId = currentUserId

        if (userId == null) {
            viewModelScope.launch {
                _updateError.emit("اطلاعات کاربر در دسترس نیست")
            }
            return
        }

        if (isUpdating) return

        viewModelScope.launch {
            isUpdating = true
            try {
                val result = userRepository.updateUserById(
                    username = username,
                    email = email,
                    phone = phone,
                    birthday = birthday,
                    gender = gender,
                    userId = userId
                )
                if (result) {
                    _success.emit(true)
                } else {
                    _updateError.emit(
                        "ذخیره اطلاعات پروفایل ناموفق بود"
                    )
                }
            } catch (_: Exception) {
                _updateError.emit(
                    "هنگام ذخیره اطلاعات خطایی رخ داد"
                )
            } finally {
                isUpdating = false
            }
        }
    }

    fun loadUserData(user: UserEntity) {
        currentUserId = user.id

        username = user.username
        email = user.email.orEmpty()
        phone = user.phone.orEmpty()
        birthday = user.birthday.orEmpty()
        gender = user.gender
    }

    fun getUser(): Flow<UserEntity?> = userRepository.getUser()

    fun addUser(enterUser: UserEntity) {
        viewModelScope.launch {
            val result = userRepository.addUser(enterUser)
            _message.emit(
                value = if (result) "ذخیره‌سازی با موفقیت انجام شد"
                else "ذخیره‌سازی ناموفق بود"
            )
        }
    }

    fun saveUserAvatar(
        uri: Uri,
        userId: Int
    ) {
        if (isUpdatingAvatar) return

        isUpdatingAvatar = true

        viewModelScope.launch {
            var newAvatarFile: File? = null
            var databaseUpdated = false

            try {
                /* val oldAvatar = withContext(Dispatchers.IO) {
                     userRepository.getUserById(userId).avatar
                 }

                 newAvatarFile = withContext(Dispatchers.IO) {
                     copyAvatarToInternalStorage(uri, userId)
                 }*/

                val avatarFile = withContext(Dispatchers.IO) {
                    copyAvatarToInternalStorage(
                        uri = uri,
                        userId = userId
                    )
                }

                newAvatarFile = avatarFile

                val isUpdated = userRepository.updateUserAvatar(
                    avatar = avatarFile.absolutePath,
                    userId = userId
                )
                databaseUpdated = true

                if (!isUpdated) {
                    throw IOException("Failed to update user avatar in database")
                }

                // مسیر عکس جدید با موفقیت در دیتابیس ثبت شده است.
                databaseUpdated = true

                withContext(Dispatchers.IO) {
                    cleanUpPreviousAvatar(
                        userId = userId,
                        currentAvatar = avatarFile
                    )
                }

                _avatarUpdateResult.emit(true)

            } catch (e: CancellationException) {
                // فقط در صورت ثبت نشدن عکس در دیتابیس،
                // فایل جدید را حذف می‌کنیم.
                if (!databaseUpdated) {
                    withContext(NonCancellable + Dispatchers.IO) {
                        newAvatarFile?.delete()
                    }
                }
                throw e
            } catch (_: Exception) {
                if (!databaseUpdated) {
                    withContext(NonCancellable + Dispatchers.IO) {
                        newAvatarFile?.delete()
                    }
                }
                _avatarUpdateResult.emit(false)
            } finally {
                isUpdatingAvatar = false
            }
        }
    }

    @SuppressLint("ExifInterface")
    private fun copyAvatarToInternalStorage(
        uri: Uri,
        userId: Int
    ): File {

        val mimeType = context.contentResolver.getType(uri)

        if (mimeType != null && !mimeType.startsWith("image/")) {
            throw IOException("Selected file is not an image")
        }

        // مرحله اول: خواندن ابعاد اصلی تصویر
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: throw IOException("Could not open selected image")

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("Invalid image")
        }

        // مرحله دوم: کاهش ابعاد تصویر هنگام Decode
        var sampleSize = 1
        val maxSize = 1024

        while (
            bounds.outWidth / sampleSize > maxSize ||
            bounds.outHeight / sampleSize > maxSize
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IOException("Could not decode selected image")

        var outputBitmap: Bitmap? = null
        var destination: File? = null

        try {
            // مرحله سوم: خواندن جهت اصلی عکس
            val orientation = runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            // اصلاح جهت عکس
            val correctedBitmap = applyExifOrientation(
                bitmap,
                orientation
            )

            outputBitmap = correctedBitmap

            // مرحله چهارم: آماده‌سازی پوشه ذخیره
            val avatarDirectory = File(
                context.filesDir,
                "profile"
            )

            if (!avatarDirectory.exists() && !avatarDirectory.mkdirs()) {
                throw IOException("Could not create profile directory")
            }

            // مرحله پنجم: ذخیره با فرمت WebP
            destination = File.createTempFile(
                "avatar_${userId}_",
                ".webp",
                avatarDirectory
            )

            val format = if (Build.VERSION.SDK_INT >= 30) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }

            FileOutputStream(destination).use { output ->
                val successful = correctedBitmap.compress(
                    format,
                    85,
                    output
                )

                if (!successful) {
                    throw IOException("Could not compress image")
                }
            }

            return destination

        } catch (e: Exception) {
            destination?.delete()
            throw e

        } finally {
            if (outputBitmap != null && outputBitmap !== bitmap) {
                outputBitmap.recycle()
            }

            bitmap.recycle()
        }
    }

    private fun applyExifOrientation(
        bitmap: Bitmap,
        orientation: Int
    ): Bitmap {

        val matrix = Matrix()

        when (orientation) {

            ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                matrix.setScale(-1f, 1f)

            ExifInterface.ORIENTATION_ROTATE_180 ->
                matrix.setRotate(180f)

            ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                matrix.setScale(1f, -1f)

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_90 ->
                matrix.setRotate(90f)

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_270 ->
                matrix.setRotate(270f)

            else -> return bitmap
        }

        return Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
    }

    private fun cleanUpPreviousAvatar(
        userId: Int,
        currentAvatar: File
    ) {
        val directory = File(
            context.filesDir,
            "profile"
        )
        val currentPath = runCatching {
            currentAvatar.canonicalPath
        }.getOrNull() ?: return

        directory.listFiles()?.forEach { file ->
            val isUserAvatar = file.isFile && file.name.startsWith("avatar_${userId}_")

            val isCurrentAvatar = runCatching {
                file.canonicalPath == currentPath
            }.getOrDefault(false)

            if (isUserAvatar && !isCurrentAvatar) {
                file.delete()
            }
        }
    }
}