package com.zero.amaraty.data.records

import com.zero.amaraty.data.db.AuditLogEntity
import com.zero.amaraty.data.db.PropertyEntity
import com.zero.amaraty.data.db.PropertySummary
import com.zero.amaraty.data.db.RecordsDao
import com.zero.amaraty.data.db.UnitEntity
import com.zero.amaraty.domain.records.OccupancyStatus
import com.zero.amaraty.domain.records.PropertyType
import com.zero.amaraty.domain.records.UnitType
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

/** Already validated by the domain layer; the repository only persists it. */
data class NewProperty(
    val name: String,
    val type: PropertyType,
    val governorate: String?,
    val city: String?,
    val floorCount: Int?,
    val hasElevator: Boolean,
    val hasGarage: Boolean,
    val hasShops: Boolean,
)

data class NewUnit(
    val propertyId: String,
    val unitNumber: String,
    val floorNumber: Int,
    val type: UnitType,
    val areaHundredths: Long?,
    val allocationWeight: Long,
    val occupancy: OccupancyStatus,
)

enum class CreateUnitResult {
    CREATED,
    DUPLICATE_NUMBER,
}

@Singleton
class PropertyRepository @Inject constructor(
    private val dao: RecordsDao,
) {
    fun observeProperties(): Flow<List<PropertySummary>> = dao.observePropertySummaries()

    fun observeProperty(propertyId: String): Flow<PropertyEntity?> = dao.observeProperty(propertyId)

    fun observeUnits(propertyId: String): Flow<List<UnitEntity>> = dao.observeUnits(propertyId)

    suspend fun createProperty(input: NewProperty): String {
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val property = PropertyEntity(
            id = id,
            name = input.name,
            propertyType = input.type.name,
            governorate = input.governorate,
            city = input.city,
            addressText = null,
            floorCount = input.floorCount,
            hasElevator = input.hasElevator,
            hasGarage = input.hasGarage,
            hasShops = input.hasShops,
            createdAtEpochMillis = now,
            updatedAtEpochMillis = now,
        )
        dao.createProperty(property, audit("PROPERTY", id, "CREATED", "Property record created", now))
        return id
    }

    suspend fun createUnit(input: NewUnit): CreateUnitResult {
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val unit = UnitEntity(
            id = id,
            propertyId = input.propertyId,
            unitNumber = input.unitNumber,
            floorNumber = input.floorNumber,
            unitType = input.type.name,
            areaHundredths = input.areaHundredths,
            allocationWeight = input.allocationWeight,
            occupancyStatus = input.occupancy.name,
            factualNotes = null,
            createdAtEpochMillis = now,
            updatedAtEpochMillis = now,
        )
        val created = dao.createUnit(unit, audit("UNIT", id, "CREATED", "Unit record created", now))
        return if (created) CreateUnitResult.CREATED else CreateUnitResult.DUPLICATE_NUMBER
    }

    // Summaries are fixed English text on purpose: the audit log must never contain names or other personal data.
    private fun audit(entityType: String, entityId: String, action: String, summary: String, at: Long) =
        AuditLogEntity(
            id = UUID.randomUUID().toString(),
            entityType = entityType,
            entityId = entityId,
            action = action,
            occurredAtEpochMillis = at,
            safeSummary = summary,
        )
}
