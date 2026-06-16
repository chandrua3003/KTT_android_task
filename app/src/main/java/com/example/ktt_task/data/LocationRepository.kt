package com.example.ktt_task.data

import com.example.ktt_task.data.model.LocationPoint
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.Sort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor(
    private val realm: Realm,
) {

    suspend fun save(userId: String, latitude: Double, longitude: Double, timestamp: Long) {
        realm.write {
            copyToRealm(LocationPoint().apply {
                this.userId = userId
                this.latitude = latitude
                this.longitude = longitude
                this.timestamp = timestamp
            })
        }
    }

    fun observe(userId: String): Flow<List<LocationPoint>> {
        return realm.query<LocationPoint>("userId == $0", userId)
            .sort("timestamp", Sort.DESCENDING)
            .asFlow()
            .map { it.list.toList() }
    }

    fun history(userId: String): List<LocationPoint> {
        return realm.query<LocationPoint>("userId == $0", userId)
            .sort("timestamp", Sort.ASCENDING)
            .find()
            .toList()
    }
}
