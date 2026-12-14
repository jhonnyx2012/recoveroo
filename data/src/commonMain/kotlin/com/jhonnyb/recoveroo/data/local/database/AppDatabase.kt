package com.jhonnyb.recoveroo.data.local.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.jhonnyb.recoveroo.data.local.dao.ExerciseDao
import com.jhonnyb.recoveroo.data.local.dao.RoutineDao
import com.jhonnyb.recoveroo.data.local.dao.SessionLogDao
import com.jhonnyb.recoveroo.data.local.entity.ExerciseEntity
import com.jhonnyb.recoveroo.data.local.entity.RoutineEntity
import com.jhonnyb.recoveroo.data.local.entity.RoutineExerciseEntity
import com.jhonnyb.recoveroo.data.local.entity.SessionExerciseLogEntity
import com.jhonnyb.recoveroo.data.local.entity.SessionLogEntity

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        SessionLogEntity::class,
        SessionExerciseLogEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun sessionLogDao(): SessionLogDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
