//package com.example.dhis2patientapp.ui_part
//
//import android.util.Log
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.AlertDialog
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.dhis2patientapp.DHIS2Application
//import com.example.dhis2patientapp.data.models.OrganisationUnitModel
//import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModel
//import com.example.dhis2patientapp.viewmodels.organisationunit.OrganisationUnitViewModelFactory
//import org.hisp.dhis.android.core.organisationunit.OrganisationUnitTree
//import org.hisp.dhis.mobile.ui.designsystem.component.InputOrgUnit
//import org.hisp.dhis.mobile.ui.designsystem.component.OrgBottomSheet
//import org.hisp.dhis.mobile.ui.designsystem.component.OrgTreeItem
//import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
//
//@Composable
//fun OrganisationUnitScreen() {
//
//    val application =
//        LocalContext.current.applicationContext as DHIS2Application
//
//    val factory = OrganisationUnitViewModelFactory(
//        application.metadataRepository
//    )
//
//    val viewModel: OrganisationUnitViewModel = viewModel(
//        factory = factory
//    )
//
//    val state by viewModel.state.collectAsState()
//    var showOrganisationUnits by remember { mutableStateOf(false)}
//    val orgTreeItems = buildOrganisationUnitTree(
//        organisationUnits = state.organisationUnits,
//        selectedId = state.selectedOrganisationUnit?.id
//    )
//
//    LaunchedEffect(Unit) {
//        viewModel.loadOrganisationUnits()
//    }
//
//
//    LaunchedEffect(showOrganisationUnits) {
//        Log.d(
//            "OrganisationUnitScreen",
//            "showOrganisationUnits = $showOrganisationUnits"
//        )
//    }
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(24.dp),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        InputOrgUnit(
//            title = "Organisation unit",
//            inputText = state.selectedOrganisationUnit?.name,
//            isRequiredField = true,
//            onOrgUnitActionCLicked = {
//                Log.i("OrganisationUnitScreen", "BEFORE = $showOrganisationUnits")
//
//                showOrganisationUnits = true
//
//                Log.i("OrganisationUnitScreen", "AFTER = $showOrganisationUnits")
//            },
//            onValueChanged = {
//                    value ->
//                if (value.isNullOrEmpty()){
//                    viewModel.clearOrganisationUnit()
//                }
//            }
//
//        )
//
//
//        if (state.isLoading) {
//
//            Text("Loading organisation units...")
//
//        } else if (state.errorMessage != null) {
//
//            Text(
//                text = state.errorMessage ?: "Unknown error"
//            )
//
//        } else {
//
//            Text(
//                text = "Total: ${state.organisationUnits.size}"
//            )
//
//        }
//    }
//    if (showOrganisationUnits) {
//        OrgBottomSheet(
//            orgTreeItems = orgTreeItems,
//            onDismiss = {
//                showOrganisationUnits = false
//            },
//            onItemClick = { uid ->
//                Log.d(
//                    "OrganisationUnitScreen", "Clicked OU: $uid"
//                )
//            },
//            onSearch = { query ->
//                Log.d(
//                    "OrganisationUnitScreen",
//                    "Searching: $query"
//                )
//            },
//            onItemSelected = { uid, checked ->
//
//                if (checked) {
//
//                    val organisationUnit =
//                        state.organisationUnits.find {
//                            it.id == uid
//                        }
//
//                    organisationUnit?.let {
//                        viewModel.selectOrganisationUnit(it)
//                    }
//                }
//            },            onDone = {
//                showOrganisationUnits = false
//            }
//
//        )
//    }
//}
//fun OrganisationUnitModel.toOrgTreeItem(
//    allOrganisationUnits: List<OrganisationUnitModel>,
//    selectedId: String?
//): OrgTreeItem {
//
//    val hasChildren = allOrganisationUnits.any {
//        it.parentId == id
//    }
//
//    return OrgTreeItem(
//            uid = id,
//            label = name,
//            hasChildren = hasChildren,
//            selected = id == selectedId,
//            level = level,
//            selectedChildrenCount = 0,
//            canBeSelected = true
//        )
//
//}
//fun buildOrganisationUnitTree(
//    organisationUnits: List<OrganisationUnitModel>,
//    selectedId: String?
//): List<OrgTreeItem> {
//
//    val result = mutableListOf<OrgTreeItem>()
//
//    fun addChildren(parentId: String?) {
//
//        val children = organisationUnits
//            .filter { it.parentId == parentId }
//            .sortedBy { it.name }
//
//        children.forEach { organisationUnit ->
//
//            result.add(
//                organisationUnit.toOrgTreeItem(
//                    allOrganisationUnits = organisationUnits,
//                    selectedId = selectedId
//                )
//            )
//
//            addChildren(organisationUnit.id)
//        }
//    }
//
//    addChildren(null)
//
//    return result
//}