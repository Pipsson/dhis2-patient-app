package com.example.dhis2patientapp.ui_part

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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.data.models.RegistrationFieldType
import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModel
import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModelFactory
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModel
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModelFactory
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.InputOrgUnit
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.InputText
import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarActionIcon
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterClientScreen(
    programId: String, onBackClick: () -> Unit
) {
    val application = LocalContext.current.applicationContext as DHIS2Application

    val factory = RegisterClientViewModelFactory(
        application.programRepository
    )

    val viewModel: RegisterClientViewModel = viewModel(
        factory = factory
    )
    val organisationUnitFactory = OrganisationUnitViewModelFactory(
        application.metadataRepository
    )
    val organisationUnitViewModel: OrganisationUnitViewModel = viewModel(
        factory = organisationUnitFactory
    )

    val state by viewModel.state.collectAsState()
    val organisationUnitState by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        organisationUnitViewModel.loadOrganisationUnits()
    }

    LaunchedEffect(programId) {
        viewModel.loadRegistrationFields(programId)
    }
    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopBar(
            modifier = Modifier.fillMaxWidth(),

            type = TopBarType.DEFAULT, colors = TopAppBarDefaults.topAppBarColors(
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

            actions = {},

            title = {
                Text("Register Client")
            })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            when {
                state.loading -> {
                    Text("Loading registration form....")
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "Error to load the form"
                    )
                }


                state.fields.isEmpty() -> {
                    Text(
                        text = "No fields available"
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        item {

                            InputOrgUnit(
                                title = "Organisation unit",
                                inputText = organisationUnitState.selectedOrganisationUnit?.name,
                                isRequiredField = true,

                                onOrgUnitActionCLicked = {
                                    showOrganisationUnits = true
                                },

                                onValueChanged = { value ->
                                    if (value.isNullOrEmpty()) {
                                        organisationUnitViewModel.clearOrganisationUnit()
                                    }
                                }
                            )
                        }
                        items(

                            items = state.fields, key = { field -> field.attributeUid }) {

                                field ->

                            when (field.valueType) {

                                RegistrationFieldType.TEXT -> {
                                    val inputValue by remember(field.attributeUid) {
                                        mutableStateOf(
                                            TextFieldValue(
                                                field.value
                                            )
                                        )
                                    }

                                    InputText(
                                        title = field.label,
                                        state = InputShellState.UNFOCUSED,
                                        inputTextFieldValue = inputValue,
                                        isRequiredField = field.mandatory,
                                        onValueChanged = { newValue ->
                                            viewModel.updateFieldValue(
                                                attributeUid = field.attributeUid,
                                                value = newValue?.text ?: ""
                                            )
                                        })
                                }

                                else -> {}

                            }


                        }
                        item {
                            Button(
                                style = ButtonStyle.FILLED, text = "Save", onClick = {
                                    viewModel.registerClient(programId)
                                }, enabled = !state.saving, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }


            }
        }
    }
}