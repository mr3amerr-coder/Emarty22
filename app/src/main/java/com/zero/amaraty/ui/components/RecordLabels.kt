package com.zero.amaraty.ui.components

import androidx.annotation.StringRes
import com.zero.amaraty.R
import com.zero.amaraty.domain.records.OccupancyStatus
import com.zero.amaraty.domain.records.PropertyType
import com.zero.amaraty.domain.records.UnitType

@StringRes
fun propertyTypeLabel(type: PropertyType): Int = when (type) {
    PropertyType.BUILDING_UNION -> R.string.property_type_building_union
    PropertyType.SINGLE_APARTMENT -> R.string.property_type_single_apartment
}

@StringRes
fun unitTypeLabel(type: UnitType): Int = when (type) {
    UnitType.RESIDENTIAL -> R.string.unit_type_residential
    UnitType.SHOP -> R.string.unit_type_shop
    UnitType.GARAGE -> R.string.unit_type_garage
    UnitType.OTHER -> R.string.unit_type_other
}

@StringRes
fun occupancyLabel(status: OccupancyStatus): Int = when (status) {
    OccupancyStatus.OCCUPIED -> R.string.occupancy_occupied
    OccupancyStatus.VACANT -> R.string.occupancy_vacant
    OccupancyStatus.UNKNOWN -> R.string.occupancy_unknown
}

// Stored values are enum names; tolerate unknown values (for example written by a newer app version).
fun parsePropertyType(stored: String): PropertyType =
    PropertyType.entries.firstOrNull { it.name == stored } ?: PropertyType.BUILDING_UNION

fun parseUnitType(stored: String): UnitType = UnitType.entries.firstOrNull { it.name == stored } ?: UnitType.OTHER

fun parseOccupancy(stored: String): OccupancyStatus =
    OccupancyStatus.entries.firstOrNull { it.name == stored } ?: OccupancyStatus.UNKNOWN
