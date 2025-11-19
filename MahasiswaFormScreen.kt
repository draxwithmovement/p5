package com.example.mahasiswaapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahasiswaapp.ui.theme.MahasiswaAppTheme
import com.example.mahasiswaapp.viewmodel.MahasiswaFormUiState
import com.example.mahasiswaapp.viewmodel.MahasiswaFormViewModel

@Composable
private fun ErrorText(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaFormScreen(
    viewModel: MahasiswaFormViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onSuccess: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onSuccess()
            viewModel.onSuccessHandled()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    MahasiswaFormScreenContent(
        state = state,
        programStudiOptions = viewModel.programStudiOptions,
        onNavigateBack = onNavigateBack,
        onNamaChange = viewModel::updateNama,
        onNimChange = viewModel::updateNim,
        onJurusanChange = viewModel::updateJurusan,
        onTahunAngkatanChange = viewModel::updateTahunAngkatan,
        onIpkChange = viewModel::updateIpk,
        onSubmit = viewModel::submit,
        snackbarHostState = snackbarHostState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaFormScreenContent(
    state: MahasiswaFormUiState,
    programStudiOptions: List<String>,
    onNavigateBack: () -> Unit,
    onNamaChange: (String) -> Unit,
    onNimChange: (String) -> Unit,
    onJurusanChange: (String) -> Unit,
    onTahunAngkatanChange: (String) -> Unit,
    onIpkChange: (String) -> Unit,
    onSubmit: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    // local UI state for dropdown
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Tambah Mahasiswa") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Nama
            OutlinedTextField(
                value = state.nama,
                onValueChange = onNamaChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama Lengkap") },
                isError = state.namaError != null,
                singleLine = true
            )
            state.namaError?.let { ErrorText(it) }

            // NIM
            OutlinedTextField(
                value = state.nim,
                onValueChange = { v -> onNimChange(v.filter { it.isDigit() }) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("NIM") },
                isError = state.nimError != null,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            state.nimError?.let { ErrorText(it) }

            // Program Studi - exposed dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = state.jurusan,
                    onValueChange = { /* readOnly - selection via menu */ },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(), // <- penting: anchor menu ke TextField
                    label = { Text("Program Studi") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    isError = state.jurusanError != null,
                    singleLine = true
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    programStudiOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onJurusanChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
            state.jurusanError?.let { ErrorText(it) }

            // Tahun Angkatan
            OutlinedTextField(
                value = state.tahunAngkatan,
                onValueChange = { v -> onTahunAngkatanChange(v.filter { it.isDigit() }) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tahun Angkatan") },
                isError = state.tahunAngkatanError != null,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            state.tahunAngkatanError?.let { ErrorText(it) }

            // IPK
            OutlinedTextField(
                value = state.ipk,
                onValueChange = { v ->
                    // allow digits and dot/comma
                    val filtered = v.filter { it.isDigit() || it == '.' || it == ',' }
                    onIpkChange(filtered)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("IPK") },
                isError = state.ipkError != null,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            state.ipkError?.let { ErrorText(it) }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.isFormValid && !state.isSubmitting
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.width(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewMahasiswaForm() {
    MahasiswaAppTheme {
        Surface {
            MahasiswaFormScreenContent(
                state = MahasiswaFormUiState(
                    nama = "Alya Putri",
                    nim = "23123456",
                    jurusan = "Teknik Informatika",
                    tahunAngkatan = "2022",
                    ipk = "3.80",
                    namaError = null,
                    nimError = null,
                    jurusanError = null,
                    tahunAngkatanError = null,
                    ipkError = null,
                    isSubmitting = false,
                    isSuccess = false,
                    errorMessage = null
                ),
                programStudiOptions = listOf("Teknik Informatika", "Sistem Informasi"),
                onNavigateBack = {},
                onNamaChange = {},
                onNimChange = {},
                onJurusanChange = {},
                onTahunAngkatanChange = {},
                onIpkChange = {},
                onSubmit = {},
                snackbarHostState = SnackbarHostState()
            )
        }
    }
}
