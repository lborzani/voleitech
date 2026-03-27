package com.voleitech.ui.roster

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.voleitech.domain.model.Dominance
import com.voleitech.domain.model.PlayerPosition

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerEditScreen(
    teamId: Long,
    playerId: Long?,
    onBack: () -> Unit,
    viewModel: PlayerEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onClearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (playerId == null) "Novo Jogador" else "Editar Jogador") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            CircularProgressIndicator(Modifier.fillMaxSize())
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview do token + radar chart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerToken(
                    player = uiState.toPlayer(teamId, playerId ?: 0L),
                    modifier = Modifier.size(56.dp)
                )
                RadarChart(
                    data = RadarChartData(
                        attack = uiState.attackRating / 10f,
                        block = uiState.blockRating / 10f,
                        reception = uiState.receptionRating / 10f,
                        serve = uiState.serveRating / 10f,
                        defense = uiState.defenseRating / 10f,
                        setting = uiState.settingRating / 10f
                    ),
                    modifier = Modifier.size(120.dp)
                )
            }

            HorizontalDivider()

            // Dados basicos
            OutlinedTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = { Text("Nome") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.number,
                onValueChange = viewModel::onNumberChange,
                label = { Text("Numero da camisa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            PositionDropdown(
                selected = uiState.position,
                onSelect = viewModel::onPositionChange
            )

            DominanceDropdown(
                selected = uiState.dominance,
                onSelect = viewModel::onDominanceChange
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = uiState.isCaptain, onCheckedChange = viewModel::onCaptainChange)
                Text("Capitao", style = MaterialTheme.typography.bodyLarge)
            }

            HorizontalDivider()

            // Ratings
            Text("Ratings", style = MaterialTheme.typography.titleMedium)

            RatingSlider("Ataque", uiState.attackRating, viewModel::onAttackRatingChange)
            RatingSlider("Bloqueio", uiState.blockRating, viewModel::onBlockRatingChange)
            RatingSlider("Recepcao", uiState.receptionRating, viewModel::onReceptionRatingChange)
            RatingSlider("Saque", uiState.serveRating, viewModel::onServeRatingChange)
            RatingSlider("Defesa", uiState.defenseRating, viewModel::onDefenseRatingChange)
            RatingSlider("Levantamento", uiState.settingRating, viewModel::onSettingRatingChange)

            Button(
                onClick = viewModel::onSave,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.name.isNotBlank() && uiState.number.isNotBlank()
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Text("Salvar", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun RatingSlider(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$value / 10", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 1f..10f,
            steps = 8
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PositionDropdown(selected: PlayerPosition, onSelect: (PlayerPosition) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Posicao") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PlayerPosition.entries.forEach { position ->
                DropdownMenuItem(
                    text = { Text(position.label) },
                    onClick = { onSelect(position); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DominanceDropdown(selected: Dominance, onSelect: (Dominance) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Dominancia") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Dominance.entries.forEach { dominance ->
                DropdownMenuItem(
                    text = { Text(dominance.label) },
                    onClick = { onSelect(dominance); expanded = false }
                )
            }
        }
    }
}
