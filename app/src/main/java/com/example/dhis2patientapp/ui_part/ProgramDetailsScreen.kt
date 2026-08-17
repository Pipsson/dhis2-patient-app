package com.example.dhis2patientapp.ui_part

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.viewmodels.programdetails.ProgramDetailsViewModel
import com.example.dhis2patientapp.viewmodels.programdetails.ProgramDetailsViewModelFactory
import com.example.dhis2patientapp.viewmodels.programs.ProgramViewModelFactory
import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarActionIcon
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarType
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramDetailsScreen(
    programId: String,
    onRegisterClient: () -> Unit,
    onBackClick: () -> Unit,

) {
    val application = LocalContext.current.applicationContext as DHIS2Application

    val factory = ProgramDetailsViewModelFactory(
        application.programRepository
    )

    val viewModel: ProgramDetailsViewModel = viewModel(
        factory = factory
    )

    val state  by viewModel.state.collectAsState()
    LaunchedEffect(programId) {

        viewModel.loadProgram(programId)
        viewModel.loadRegistrationAttributes(programId)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        TopBar(
            modifier = Modifier.fillMaxWidth(),
            title = { Text(text = state.program?.name ?: "Program") },
            type = TopBarType.DEFAULT,
            actions = {},
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF2196F3),
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White,
                actionIconContentColor = Color.White
            ),
            navigationIcon = {
                TopBarActionIcon(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick
                )
            },

            )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Text(
                text = "Program Details"
            )

            Text(
                text = "Program ID: $programId"
            )

            Button(
                onClick = onRegisterClient
            ) {
                Text("Register New Client")
            }
        }
    }
}