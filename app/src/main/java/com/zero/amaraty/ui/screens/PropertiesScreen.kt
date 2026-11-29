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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zero.amaraty.R
import com.zero.amaraty.data.db.PropertyEntity
import com.zero.amaraty.ui.components.AmaratyScaffold
import com.zero.amaraty.ui.components.parsePropertyType
import com.zero.amaraty.ui.components.propertyTypeLabel
import com.zero.amaraty.ui.localizeNumber
import kotlinx.coroutines.launch

private val FabClearance = 88.dp

@Composable
fun PropertiesScreen(
    useArabicDigits: Boolean,
    onOpenProperty: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: PropertiesViewModel = hiltViewModel(),
) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveFailedMessage = stringResource(R.string.save_failed)

    AmaratyScaffold(
        title = stringResource(R.string.properties_title),
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_property)) },
            )
        },
    ) { innerPadding ->
        val list = properties
        when {
            list == null -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            list.isEmpty() -> EmptyState(
                title = stringResource(R.string.properties_empty_title),
                body = stringResource(R.string.properties_empty_body),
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
                items(list, key = { it.property.id }) { summary ->
                    PropertyCard(
                        property = summary.property,
                        unitCount = summary.unitCount,
                        useArabicDigits = useArabicDigits,
                        onClick = { onOpenProperty(summary.property.id) },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddPropertyDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { input ->
                viewModel.addProperty(input) { newId ->
                    if (newId != null) {
                        showAddDialog = false
                        onOpenProperty(newId)
                    } else {
                        scope.launch { snackbarHostState.showSnackbar(saveFailedMessage) }
                    }
                }
            },
        )
    }
}

@Composable
private fun PropertyCard(
    property: PropertyEntity,
    unitCount: Int,
    useArabicDigits: Boolean,
    onClick: () -> Unit,
) {
    val subtitle = listOfNotNull(
        stringResource(propertyTypeLabel(parsePropertyType(property.propertyType))),
        listOfNotNull(property.governorate, property.city).joinToString(" - ").ifEmpty { null },
    ).joinToString(" · ")

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(property.name, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.units_count, localizeNumber(unitCount.toLong(), useArabicDigits)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
internal fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
