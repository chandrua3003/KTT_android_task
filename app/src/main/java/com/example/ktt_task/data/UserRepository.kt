package com.example.ktt_task.data

import com.example.ktt_task.data.model.User
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import org.mongodb.kbson.ObjectId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val realm: Realm,
) {

    suspend fun signup(name: String, email: String, password: String): Result<String> {
        val existing = realm.query<User>("email == $0", email.trim().lowercase()).first().find()
        if (existing != null) {
            return Result.failure(IllegalStateException("Account already exists"))
        }
        val saved = realm.write {
            copyToRealm(User().apply {
                this.name = name.trim()
                this.email = email.trim().lowercase()
                this.password = password
            })
        }
        return Result.success(saved.id.toHexString())
    }

    suspend fun login(email: String, password: String): Result<String> {
        val user = realm.query<User>("email == $0", email.trim().lowercase()).first().find()
            ?: return Result.failure(IllegalStateException("No account found"))
        if (user.password != password) {
            return Result.failure(IllegalStateException("Wrong password"))
        }
        return Result.success(user.id.toHexString())
    }

    fun getById(userId: String): User? {
        return realm.query<User>("id == $0", ObjectId(userId)).first().find()
    }
}
