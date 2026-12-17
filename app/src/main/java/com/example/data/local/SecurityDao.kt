package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityDao {

    @Query("SELECT * FROM trusted_apps ORDER BY addedAtMillis DESC")
    fun observeTrustedApps(): Flow<List<TrustedAppEntity>>

    @Query("SELECT packageName FROM trusted_apps")
    suspend fun getTrustedPackageNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun trustApp(entity: TrustedAppEntity)

    @Query("DELETE FROM trusted_apps WHERE packageName = :packageName")
    suspend fun untrustApp(packageName: String)
}
