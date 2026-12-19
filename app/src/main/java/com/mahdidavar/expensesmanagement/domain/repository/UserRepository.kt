package com.mahdidavar.expensesmanagement.domain.repository

import com.mahdidavar.expensesmanagement.data.local.database.entity.Gender
import com.mahdidavar.expensesmanagement.data.local.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    fun getUser(): Flow<UserEntity?>

    suspend fun addUser(user: UserEntity): Boolean

    suspend fun updateUserById(
        username: String,
        phone: String,
        email: String,
        birthday: String,
        gender: Gender,
        userId: Int
    ): Boolean

    suspend fun getUserById(userId: Int): UserEntity

    suspend fun updateUserAvatar(
        avatar: String,
        userId: Int
    ): Boolean

    suspend fun getUserByUsername(
        username: String
    ): UserEntity?
}