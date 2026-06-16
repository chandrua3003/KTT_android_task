package com.example.ktt_task.data.di

import com.example.ktt_task.data.model.LocationPoint
import com.example.ktt_task.data.model.User
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RealmModule {

    @Provides
    @Singleton
    fun provideRealm(): Realm {
        val config = RealmConfiguration.Builder(
            schema = setOf(User::class, LocationPoint::class)
        ).name("ktt.realm").build()
        return Realm.open(config)
    }
}
