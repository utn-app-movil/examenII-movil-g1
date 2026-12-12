package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for local caching of event registrations.
 */
@Dao
interface EveDao {
    @Query("SELECT * FROM tbl_events ORDER BY eventDateTime ASC")
    fun getAllFlow(): Flow<List<EveEntity>>

    @Query("SELECT * FROM tbl_events ORDER BY eventDateTime ASC")
    suspend fun getAll(): List<EveEntity>

    @Query("SELECT * FROM tbl_events WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): EveEntity?

    @Query(
        "SELECT * FROM tbl_events " +
            "WHERE LOWER(TRIM(venue)) = LOWER(TRIM(:venue)) " +
            "AND TRIM(eventDateTime) = TRIM(:eventDateTime) " +
            "AND LOWER(TRIM(seatNumber)) = LOWER(TRIM(:seatNumber)) " +
            "AND recordId != :excludeRecordId " +
            "LIMIT 1"
    )
    suspend fun findSeatConflict(
        venue: String,
        eventDateTime: String,
        seatNumber: String,
        excludeRecordId: String
    ): EveEntity?

    @Query(
        "SELECT * FROM tbl_events " +
            "WHERE TRIM(id) = TRIM(:personId) " +
            "AND LOWER(TRIM(venue)) = LOWER(TRIM(:venue)) " +
            "AND TRIM(eventDateTime) = TRIM(:eventDateTime) " +
            "AND recordId != :excludeRecordId " +
            "LIMIT 1"
    )
    suspend fun findPersonEventConflict(
        personId: String,
        venue: String,
        eventDateTime: String,
        excludeRecordId: String
    ): EveEntity?

    @Upsert
    suspend fun upsert(entity: EveEntity)

    @Upsert
    suspend fun upsertAll(entities: List<EveEntity>)

    @Query("DELETE FROM tbl_events WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)

    @Query("DELETE FROM tbl_events")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(entities: List<EveEntity>) {
        clearAll()
        if (entities.isNotEmpty()) {
            upsertAll(entities)
        }
    }
}
