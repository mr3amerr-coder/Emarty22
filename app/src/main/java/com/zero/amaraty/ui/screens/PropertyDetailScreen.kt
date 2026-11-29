package com.zero.amaraty.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zero.amaraty.R
import com.zero.amaraty.data.db.PropertyEntity
import com.zero.amaraty.data.db.UnitEntity
import com.zero.amaraty.data.records.CreateUnitResult
import com.zero.amaraty.domain.records.AreaFormatter
import com.zero.amaraty.ui.components.AmaratyScaffold
import com.zero.amaraty.ui.components.occupancyLabel
import com.zero.amaraty.ui.components.parseOccupancy
import com.zero.amaraty.ui.components.parsePropertyType
import com.zero.amaraty.ui.components.parseUnitType
import com.zero.amaraty.ui.components.propertyTypeLabel
import com.zero.amaraty.ui.components.unitTypeLabel
import com.zero.amaraty.ui.localizeDigits
import com.zero.amaraty.ui.localizeNumber
import kotlinx.coroutines.launch

private val FabClearance = 88.dp

@Composable
fun PropertyDetailScreen(
    useArabicDigits: Boolean,
    onBack: () -> Unit,
    viewModel: PropertyDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showAddUnit by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveFailedMessage = stringResource(R.string.save_failed)
    val property = state.property

    AmaratyScaffold(
        title = property?.name ?: stringResource(R.string.properties_title),
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            if (property != null) {
                ExtendedFloatingActionButton(
                    onClick = { showAddUnit = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add_unit)) },
                )
            }
        },
    ) { innerPadding ->
        when {
            !state.loaded -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            property == null -> EmptyState(
                title = stringResource(R.string.property_not_found),
                body = "",
                modifier = Modifier.padding(innerPadding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + FabClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { PropertySummaryCard(property, useArabicDigits) }
                item {
                    Text(
                        text = stringResource(R.string.units_section) + " (" +
                            localizeNumber(state.units.size.toLong(), useArabicDigits) + ")",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (state.units.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.units_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(state.units, key = { it.id }) { unit -> UnitCard(unit, useArabicDigits) }
                }
            }
        }
    }

    if (showAddUnit && property != null) {
        AddUnitDialog(
            propertyId = property.id,
            onDismiss = { showAddUnit = false },
            onSubmit = { unit, onDuplicateNumber ->
                viewModel.addUnit(unit) { result ->
                    when (result) {
                        CreateUnitResult.CREATED -> showAddUnit = false
                        CreateUnitResult.DUPLICATE_NUMBER -> onDuplicateNumber()
                        null -> scope.launch { snackbarHostState.showSnackbar(saveFailedMessage) }
                    }
                }
            },
        )
    }
}

@Composable
private fun PropertySummaryCard(property: PropertyEntity, useArabicDigits: Boolean) {
    val details = buildList {
        add(stringResource(propertyTypeLabel(parsePropertyType(property.propertyType))))
        val place = listOfNotNull(property.governorate, property.city).joinToString(" - ")
        if (place.isNotEmpty()) add(place)
        property.floorCount?.let { add(stringResource(R.string.floors_value, localizeNumber(it.toLong(), useArabicDigits))) }
    }
    val features = buildList {
        if (property.hasElevator) add(stringResource(R.string.has_elevator))
        if (property.hasGarage) add(stringResource(R.string.has_garage))
        if (property.hasShops) add(stringResource(R.string.has_shops))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                property.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                details.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (features.isNotEmpty()) {
                Text(
                    features.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun UnitCard(unit: UnitEntity, useArabicDigits: Boolean) {
    val details = buildList {
        add(stringResource(R.string.unit_row_floor, localizeNumber(unit.floorNumber.toLong(), useArabicDigits)))
        add(stringResource(unitTypeLabel(parseUnitType(unit.unitType))))
        unit.areaHundredths?.let {
            add(stringResource(R.string.unit_row_area, AreaFormatter.format(it, useArabicDigits)))
        }
        add(stringResource(occupancyLabel(parseOccupancy(unit.occupancyStatus))))
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.unit_row_title, localizeDigits(unit.unitNumber, useArabicDigits)),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                details.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
