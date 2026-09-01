package com.example.dhis2patientapp.ui_part

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.viewmodels.registeredclients.RegisteredClientsViewModel
import com.example.dhis2patientapp.viewmodels.registeredclients.RegisteredClientsViewModelFactory
import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarActionIcon
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisteredClientsScreen(
    programId: String, onBackClick: () -> Unit, onRegisterClient: () -> Unit
) {
    val application = LocalContext.current.applicationContext as DHIS2Application

    val factory = RegisteredClientsViewModelFactory(
        application.programRepository
    )

    val viewModel: RegisteredClientsViewModel = viewModel(
        factory = factory
    )


    val state by viewModel.state.collectAsState()

    LaunchedEffect(programId) {

        Log.d(
            "RegisteredClientsScreen",
            "LaunchedEffect START - programId: $programId"
        )
        viewModel.loadRegisteredClients(programId)
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopBar(modifier = Modifier.fillMaxWidth(), type = TopBarType.DEFAULT, navigationIcon = {
            TopBarActionIcon(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBackClick
            )
        }, actions = {}, title = {
            Text("Registered Clients")
        })

        when {

            state.loading -> {
                Text("Loading clients...")
            }

            state.errorMessages != null -> {
                Text(
                    text = state.errorMessages ?: "Failed to load clients"
                )
            }

            state.clients.isEmpty() -> {
                Text("No registered clients")
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = state.clients, key = { client ->
                            client.teiUid
                        }) { client ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {

                            Text(
                                text = "${client.caseFirstName} " + client.caseLastName
                            )

                            Text(
                                text = "Case ID: " + client.caseSystemId
                            )
                        }
                    }
                }
            }
        }
    }
}