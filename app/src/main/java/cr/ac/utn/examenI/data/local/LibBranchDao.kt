package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface LibBranchDao {
    @Query("SELECT * FROM tbl_sedes_biblioteca ORDER BY name")
    suspend fun getAll(): List<LibBranchEntity>

    @Upsert
    suspend fun upsertAll(items: List<LibBranchEntity>)
}