package com.example.minedustmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.minedustmonitor.data.model.MedicionPolvo
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicionPolvoDao {
    @Query("SELECT * FROM mediciones_polvo ORDER BY fecha_medicion DESC")
    fun getAll(): Flow<List<MedicionPolvo>>

    @Query("SELECT * FROM mediciones_polvo WHERE id = :id")
    suspend fun getById(id: Int): MedicionPolvo?

    @Insert
    suspend fun insert(medicion: MedicionPolvo)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mediciones: List<MedicionPolvo>)

    @Update
    suspend fun update(medicion: MedicionPolvo)

    @Delete
    suspend fun delete(medicion: MedicionPolvo)

    @Query("DELETE FROM mediciones_polvo WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM mediciones_polvo WHERE estado_alerta = 'Peligro' ORDER BY fecha_medicion DESC LIMIT 10")
    fun getAlertasPeligro(): Flow<List<MedicionPolvo>>
}