package com.zero.amaraty.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(property: PropertyEntity)

    @Query("SELECT * FROM properties ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties WHERE id = :propertyId LIMIT 1")
    suspend fun getById(propertyId: String): PropertyEntity?
}

@Dao
interface UnitDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(unit: UnitEntity)

    @Query("SELECT * FROM units WHERE propertyId = :propertyId ORDER BY floorNumber, unitNumber")
    fun observeForProperty(propertyId: String): Flow<List<UnitEntity>>

    @Query("SELECT * FROM units WHERE id = :unitId LIMIT 1")
    suspend fun getById(unitId: String): UnitEntity?
}

@Dao
interface AuditLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun append(entry: AuditLogEntity)

    @Query("SELECT * FROM audit_log ORDER BY occurredAtEpochMillis DESC")
    fun observeRecent(): Flow<List<AuditLogEntity>>
}

/** A property together with how many units are registered under it. */
data class PropertySummary(
    @Embedded val property: PropertyEntity,
    val unitCount: Int,
)

/**
 * Writes a record and its audit entry in one transaction, so a record can never exist
 * without the matching audit trail (or the reverse).
 */
@Dao
abstract class RecordsDao {
    @Query(
        "SELECT p.*, (SELECT COUNT(*) FROM units u WHERE u.propertyId = p.id) AS unitCount " +
            "FROM properties p ORDER BY p.name COLLATE NOCASE",
    )
    abstract fun observePropertySummaries(): Flow<List<PropertySummary>>

    @Query("SELECT * FROM properties WHERE id = :propertyId LIMIT 1")
    abstract fun observeProperty(propertyId: String): Flow<PropertyEntity?>

    @Query("SELECT * FROM units WHERE propertyId = :propertyId ORDER BY floorNumber, unitNumber")
    abstract fun observeUnits(propertyId: String): Flow<List<UnitEntity>>

    @Query("SELECT COUNT(*) FROM units WHERE propertyId = :propertyId AND unitNumber = :unitNumber")
    abstract suspend fun countUnitsWithNumber(propertyId: String, unitNumber: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertProperty(property: PropertyEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertUnit(unit: UnitEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertAudit(entry: AuditLogEntity)

    @Transaction
    open suspend fun createProperty(property: PropertyEntity, audit: AuditLogEntity) {
        insertProperty(property)
        insertAudit(audit)
    }

    /** Returns false, without writing anything, when the unit number is already used in this property. */
    @Transaction
    open suspend fun createUnit(unit: UnitEntity, audit: AuditLogEntity): Boolean {
        if (countUnitsWithNumber(unit.propertyId, unit.unitNumber) > 0) return false
        insertUnit(unit)
        insertAudit(audit)
        return true
    }
}
