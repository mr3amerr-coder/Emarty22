package com.zero.amaraty.domain.records

/** Stored by [name]; never rename a constant without a database migration. */
enum class PropertyType {
    BUILDING_UNION,
    SINGLE_APARTMENT,
}

/** Stored by [name]; never rename a constant without a database migration. */
enum class UnitType {
    RESIDENTIAL,
    SHOP,
    GARAGE,
    OTHER,
}

/** Stored by [name]; never rename a constant without a database migration. */
enum class OccupancyStatus {
    OCCUPIED,
    VACANT,
    UNKNOWN,
}
