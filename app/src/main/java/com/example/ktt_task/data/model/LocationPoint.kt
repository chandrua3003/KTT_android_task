package com.example.ktt_task.data.model

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class LocationPoint : RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId()
    var userId: String = ""
    var latitude: Double = 0.0
    var longitude: Double = 0.0
    var timestamp: Long = 0
}
