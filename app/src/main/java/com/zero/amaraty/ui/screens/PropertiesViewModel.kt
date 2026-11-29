package com.zero.amaraty.ui.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.zero.amaraty.data.db.PropertyEntity
import com.zero.amaraty.data.db.PropertySummary
import com.zero.amaraty.data.db.UnitEntity
import com.zero.amaraty.data.records.CreateUnitResult
import com.zero.amaraty.data.records.NewProperty
import com.zero.amaraty.data.records.NewUnit
import com.zero.amaraty.data.records.PropertyRepository
import com.zero.amaraty.ui.navigation.PropertyDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SUBSCRIPTION_TIMEOUT_MS = 5_000L

@HiltViewModel
class PropertiesViewModel @Inject constructor(
    private val repository: PropertyRepository,
) : ViewModel() {
    /** `null` while the first query is running. */
    val properties: StateFlow<List<PropertySummary>?> = repository.observeProperties()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS), null)

    private var saving = false

    /** Calls [onResult] with the new property's id, or `null` when saving failed. Ignored while a save is running. */
    fun addProperty(input: NewProperty, onResult: (String?) -> Unit) {
        if (saving) return
        saving = true
        viewModelScope.launch {
            val id = try {
                repository.createProperty(input)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                null
            } finally {
                saving = false
            }
            onResult(id)
        }
    }
}

data class PropertyDetailState(
    val loaded: Boolean = false,
    val property: PropertyEntity? = null,
    val units: List<UnitEntity> = emptyList(),
)

@HiltViewModel
class PropertyDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: PropertyRepository,
) : ViewModel() {
    val propertyId: String = savedStateHandle.toRoute<PropertyDetailRoute>().propertyId

    val state: StateFlow<PropertyDetailState> = combine(
        repository.observeProperty(propertyId),
        repository.observeUnits(propertyId),
    ) { property, units -> PropertyDetailState(loaded = true, property = property, units = units) }
        .catch { emit(PropertyDetailState(loaded = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MS), PropertyDetailState())

    private var saving = false

    /** Calls [onResult] with the outcome, or `null` when saving failed. Ignored while a save is running. */
    fun addUnit(input: NewUnit, onResult: (CreateUnitResult?) -> Unit) {
        if (saving) return
        saving = true
        viewModelScope.launch {
            val result = try {
                repository.createUnit(input)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                null
            } finally {
                saving = false
            }
            onResult(result)
        }
    }
}
