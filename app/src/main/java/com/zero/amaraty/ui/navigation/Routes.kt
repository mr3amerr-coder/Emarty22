package com.zero.amaraty.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

@Serializable
data object PropertiesRoute

@Serializable
data class PropertyDetailRoute(val propertyId: String)

@Serializable
data object MoneyToolRoute

@Serializable
data object SettingsRoute

@Serializable
data object AboutRoute
