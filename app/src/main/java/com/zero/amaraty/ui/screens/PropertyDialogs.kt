package com.zero.amaraty.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zero.amaraty.R
import com.zero.amaraty.data.records.NewProperty
import com.zero.amaraty.data.records.NewUnit
import com.zero.amaraty.domain.records.FieldIssue
import com.zero.amaraty.domain.records.FieldResult
import com.zero.amaraty.domain.records.OccupancyStatus
import com.zero.amaraty.domain.records.PropertyType
import com.zero.amaraty.domain.records.RecordValidator
import com.zero.amaraty.domain.records.UnitType
import com.zero.amaraty.domain.records.issueOrNull
import com.zero.amaraty.ui.components.CheckboxRow
import com.zero.amaraty.ui.components.ChoiceGroup
import com.zero.amaraty.ui.components.FormField
import com.zero.amaraty.ui.components.occupancyLabel
import com.zero.amaraty.ui.components.propertyTypeLabel
import com.zero.amaraty.ui.components.unitTypeLabel
import com.zero.amaraty.ui.normalizeUnitNumber

@Composable
fun AddPropertyDialog(
    onDismiss: () -> Unit,
    onSubmit: (NewProperty) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(PropertyType.BUILDING_UNION) }
    var governorate by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var floors by rememberSaveable { mutableStateOf("") }
    var hasElevator by rememberSaveable { mutableStateOf(false) }
    var hasGarage by rememberSaveable { mutableStateOf(false) }
    var hasShops by rememberSaveable { mutableStateOf(false) }
    var nameIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var governorateIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var cityIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var floorsIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }

    fun submit() {
        val nameResult = RecordValidator.requiredText(name, RecordValidator.MAX_NAME_LENGTH)
        val governorateResult = RecordValidator.optionalText(governorate, RecordValidator.MAX_PLACE_LENGTH)
        val cityResult = RecordValidator.optionalText(city, RecordValidator.MAX_PLACE_LENGTH)
        val floorsResult = RecordValidator.optionalWholeNumber(floors, 1L..RecordValidator.MAX_FLOORS.toLong())
        nameIssue = nameResult.issueOrNull()
        governorateIssue = governorateResult.issueOrNull()
        cityIssue = cityResult.issueOrNull()
        floorsIssue = floorsResult.issueOrNull()
        if (nameResult is FieldResult.Valid &&
            governorateResult is FieldResult.Valid &&
            cityResult is FieldResult.Valid &&
            floorsResult is FieldResult.Valid
        ) {
            onSubmit(
                NewProperty(
                    name = nameResult.value,
                    type = type,
                    governorate = governorateResult.value,
                    city = cityResult.value,
                    floorCount = floorsResult.value?.toInt(),
                    hasElevator = hasElevator,
                    hasGarage = hasGarage,
                    hasShops = hasShops,
                ),
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_property_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FormField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.property_name_label),
                    issue = nameIssue,
                )
                ChoiceGroup(
                    title = stringResource(R.string.property_type_label),
                    options = PropertyType.entries,
                    selected = type,
                    labelFor = ::propertyTypeLabel,
                    onSelected = { type = it },
                )
                FormField(
                    value = governorate,
                    onValueChange = { governorate = it },
                    label = stringResource(R.string.governorate_label),
                    issue = governorateIssue,
                )
                FormField(
                    value = city,
                    onValueChange = { city = it },
                    label = stringResource(R.string.city_label),
                    issue = cityIssue,
                )
                FormField(
                    value = floors,
                    onValueChange = { floors = it },
                    label = stringResource(R.string.floors_label),
                    issue = floorsIssue,
                    keyboardType = KeyboardType.Number,
                )
                CheckboxRow(stringResource(R.string.has_elevator), hasElevator) { hasElevator = it }
                CheckboxRow(stringResource(R.string.has_garage), hasGarage) { hasGarage = it }
                CheckboxRow(stringResource(R.string.has_shops), hasShops) { hasShops = it }
            }
        },
        confirmButton = { TextButton(onClick = ::submit) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/**
 * [onSubmit] receives the validated unit and a callback to invoke when the unit number is already used,
 * so the dialog can show the error on the number field and stay open.
 */
@Composable
fun AddUnitDialog(
    propertyId: String,
    onDismiss: () -> Unit,
    onSubmit: (NewUnit, onDuplicateNumber: () -> Unit) -> Unit,
) {
    var unitNumber by rememberSaveable { mutableStateOf("") }
    var floor by rememberSaveable { mutableStateOf("0") }
    var type by rememberSaveable { mutableStateOf(UnitType.RESIDENTIAL) }
    var area by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("1") }
    var occupancy by rememberSaveable { mutableStateOf(OccupancyStatus.OCCUPIED) }
    var numberIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var duplicateNumber by rememberSaveable { mutableStateOf(false) }
    var floorIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var areaIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }
    var weightIssue by rememberSaveable { mutableStateOf<FieldIssue?>(null) }

    fun submit() {
        val numberResult = RecordValidator.requiredText(
            normalizeUnitNumber(unitNumber),
            RecordValidator.MAX_UNIT_NUMBER_LENGTH,
        )
        val floorResult = RecordValidator.wholeNumber(
            floor,
            RecordValidator.MIN_FLOOR_NUMBER.toLong()..RecordValidator.MAX_FLOORS.toLong(),
        )
        val areaResult = RecordValidator.optionalAreaHundredths(area)
        val weightResult = RecordValidator.wholeNumber(weight, 1L..RecordValidator.MAX_ALLOCATION_WEIGHT)
        numberIssue = numberResult.issueOrNull()
        floorIssue = floorResult.issueOrNull()
        areaIssue = areaResult.issueOrNull()
        weightIssue = weightResult.issueOrNull()
        if (numberResult is FieldResult.Valid &&
            floorResult is FieldResult.Valid &&
            areaResult is FieldResult.Valid &&
            weightResult is FieldResult.Valid
        ) {
            onSubmit(
                NewUnit(
                    propertyId = propertyId,
                    unitNumber = numberResult.value,
                    floorNumber = floorResult.value.toInt(),
                    type = type,
                    areaHundredths = areaResult.value,
                    allocationWeight = weightResult.value,
                    occupancy = occupancy,
                ),
                { duplicateNumber = true },
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_unit_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FormField(
                    value = unitNumber,
                    onValueChange = {
                        unitNumber = it
                        duplicateNumber = false
                    },
                    label = stringResource(R.string.unit_number_label),
                    issue = numberIssue,
                    errorText = if (duplicateNumber) stringResource(R.string.unit_number_duplicate) else null,
                )
                FormField(
                    value = floor,
                    onValueChange = { floor = it },
                    label = stringResource(R.string.unit_floor_label),
                    issue = floorIssue,
                    keyboardType = KeyboardType.Number,
                )
                ChoiceGroup(
                    title = stringResource(R.string.unit_type_label),
                    options = UnitType.entries,
                    selected = type,
                    labelFor = ::unitTypeLabel,
                    onSelected = { type = it },
                )
                FormField(
                    value = area,
                    onValueChange = { area = it },
                    label = stringResource(R.string.unit_area_label),
                    issue = areaIssue,
                    keyboardType = KeyboardType.Decimal,
                )
                FormField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = stringResource(R.string.unit_weight_label),
                    issue = weightIssue,
                    hint = stringResource(R.string.unit_weight_hint),
                    keyboardType = KeyboardType.Number,
                )
                ChoiceGroup(
                    title = stringResource(R.string.occupancy_label),
                    options = OccupancyStatus.entries,
                    selected = occupancy,
                    labelFor = ::occupancyLabel,
                    onSelected = { occupancy = it },
                )
            }
        },
        confirmButton = { TextButton(onClick = ::submit) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
