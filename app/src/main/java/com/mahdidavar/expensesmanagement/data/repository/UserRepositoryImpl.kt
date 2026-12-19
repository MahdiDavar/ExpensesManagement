package com.mahdidavar.expensesmanagement.data.repository

import com.mahdidavar.expensesmanagement.data.local.database.dao.UserDao
import com.mahdidavar.expensesmanagement.data.local.database.entity.Gender
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import com.mahdidavar.expensesmanagement.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {
    override suspend fun addUser(user: UserEntity) =
        try {
            val result = userDao.insertUser(user)
            result > 0
        } catch (_: Exception) {
            false
        }

    override suspend fun updateUserById(
        username: String,
        phone: String,
        email: String,
        birthday: String,
        gender: Gender,
        userId: Int
    ): Boolean {
        return try {
            userDao.updateById(
                userName = username,
                phone = phone,
                email = email,
                birthday = birthday,
                gender = gender,
                userId = userId
            ) > 0

        } catch (_: Exception) {
            false
        }
    }

    override fun getUser(): Flow<UserEntity?> = userDao.getUser()

    override suspend fun getUserById(userId: Int) = userDao.getUserById(userId)

    override suspend fun updateUserAvatar(
        avatar: String,
        userId: Int
    ): Boolean {
        return try {
            userDao.updateUserAvatar(
                avatar,
                userId
            ) > 0
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun getUserByUsername(
        username: String
    ): UserEntity? {
        return userDao.getUserByUsername(username)
    }
}