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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.data.models.OrganisationUnitModel
import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModel
import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModelFactory
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModel
import com.example.dhis2patientapp.viewmodels.registerclientform.RegisterClientViewModelFactory
import org.hisp.dhis.android.core.common.ValueType
import org.hisp.dhis.mobile.ui.designsystem.component.Button
import org.hisp.dhis.mobile.ui.designsystem.component.ButtonStyle
import org.hisp.dhis.mobile.ui.designsystem.component.InputOrgUnit
import org.hisp.dhis.mobile.ui.designsystem.component.InputShellState
import org.hisp.dhis.mobile.ui.designsystem.component.InputText
import org.hisp.dhis.mobile.ui.designsystem.component.OrgBottomSheet
import org.hisp.dhis.mobile.ui.designsystem.component.OrgTreeItem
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
    val organisationUnitState by organisationUnitViewModel.state.collectAsState()
    var showOrganisationUnits by remember { mutableStateOf(false) }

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
                                })
                        }
                        items(

                            items = state.fields, key = { field -> field.attributeUid }) {

                                field ->

                            when (field.valueType) {

                                ValueType.TEXT -> {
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
                                                value = newValue?.text ?: "iii"
                                            )
                                        })
                                }

                                else -> {}

                            }


                        }
                        item {
                            Button(
                                style = ButtonStyle.FILLED, text = if (state.saving) {
                                    "Saving"
                                } else {
                                    "Save"
                                }, onClick = {
                                    Log.d(
                                        "RegisterClientScreen",
                                        "SAVE CLICKED"
                                    )
                                    val organisationUnitUid =
                                        organisationUnitState.selectedOrganisationUnit?.id
                                    Log.d(
                                        "RegisterClientScreen",
                                        "Selected OU: $organisationUnitUid"
                                    )
                                    if (organisationUnitUid != null) {
                                        viewModel.registerClient(
                                            programId = programId,
                                            organisationUnit = organisationUnitUid,
                                        )

                                    }
                                }, enabled = !state.saving, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }


            }
        }
        if (showOrganisationUnits) {

            val orgTreeItems = buildOrganisationUnitTree(
                organisationUnits = organisationUnitState.organisationUnits,
                selectedId = organisationUnitState.selectedOrganisationUnit?.id
            )

            OrgBottomSheet(
                orgTreeItems = orgTreeItems,

                onDismiss = {
                    showOrganisationUnits = false
                },

                onItemClick = { uid ->
                    // Optional
                },

                onSearch = { query ->
                    // Optional
                },

                onItemSelected = { uid, checked ->

                    if (checked) {

                        val organisationUnit =
                            organisationUnitState.organisationUnits.find { it.id == uid }

                        organisationUnit?.let {
                            organisationUnitViewModel.selectOrganisationUnit(it)
                        }
                    }
                },

                onDone = {
                    showOrganisationUnits = false
                })
        }
    }
}

fun OrganisationUnitModel.toOrgTreeItem(
    allOrganisationUnits: List<OrganisationUnitModel>, selectedId: String?
): OrgTreeItem {

    val hasChildren = allOrganisationUnits.any {
        it.parentId == id
    }

    return OrgTreeItem(
        uid = id,
        label = name,
        hasChildren = hasChildren,
        selected = id == selectedId,
        level = level,
        selectedChildrenCount = 0,
        canBeSelected = true
    )
}

fun buildOrganisationUnitTree(
    organisationUnits: List<OrganisationUnitModel>, selectedId: String?
): List<OrgTreeItem> {

    val result = mutableListOf<OrgTreeItem>()

    fun addChildren(parentId: String?) {

        val children = organisationUnits.filter {
            it.parentId == parentId
        }.sortedBy {
            it.name
        }

        children.forEach { organisationUnit ->

            result.add(
                organisationUnit.toOrgTreeItem(
                    allOrganisationUnits = organisationUnits, selectedId = selectedId
                )
            )

            addChildren(organisationUnit.id)
        }
    }

    addChildren(null)

    return result
}