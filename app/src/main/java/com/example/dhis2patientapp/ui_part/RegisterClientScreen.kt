package com.example.dhis2patientapp.ui_part

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.data.models.RegistrationFieldType
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModel
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModelFactory
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.InputText
import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarActionIcon
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarType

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

    val state by viewModel.state.collectAsState()

    LaunchedEffect(programId) {
        viewModel.loadRegistrationFields(programId)
    }
    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        TopBar(
            modifier = Modifier.fillMaxWidth(),

            type = TopBarType.DEFAULT,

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
            when{
                state.loading -> {
                    Text("Loading registration form....")
                }
                state.errorMessage !=null -> {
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
                    LazyColumn {
                        items(
                            items = state.fields,
                            key = { field -> field.attributeUid }
                        ) { field ->

                            when (field.valueType) {

                                RegistrationFieldType.TEXT -> {
                                    var inputValue by remember(
                                        field.attributeUid
                                    ) {
                                        mutableStateOf(
                                            TextFieldValue(field.value)
                                        )
                                    }
                                    InputText(
                                        title = field.label,
                                        state = InputShellState.UNFOCUSED,
                                        inputTextFieldValue = TextFieldValue(field.value),
                                        isRequiredField = field.mandatory,
                                        onValueChanged = { newValue ->

                                            viewModel.updateFieldValue(
                                                attributeUid = field.attributeUid,
                                                value = newValue?.text ?: ""
                                            )
                                        }
                                    )
                                }

                                RegistrationFieldType.DATE -> {
                                    Text("Date: ${field.label}")
                                }

                                RegistrationFieldType.INTEGER -> {
                                    Text("Integer: ${field.label}")
                                }

                                RegistrationFieldType.BOOLEAN -> {
                                    Text("Boolean: ${field.label}")
                                }

                                RegistrationFieldType.OPTION_SET -> {
                                    Text("Option: ${field.label}")
                                }

                                RegistrationFieldType.GEOLOCATION -> {
                                    Text("Location: ${field.label}")
                                }
                            }
                        }
                    }
                }


            }

            // Registration form will be added here.
        }
    }
}