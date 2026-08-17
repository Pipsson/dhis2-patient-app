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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.data.models.ProgramModel
import com.example.dhis2patientapp.viewmodels.programs.ProgramViewModel
import com.example.dhis2patientapp.viewmodels.programs.ProgramViewModelFactory
import org.hisp.dhis.mobile.ui.designsystem.component.AdditionalInfoItem
import org.hisp.dhis.mobile.ui.designsystem.component.ListCard
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardDescriptionModel
import org.hisp.dhis.mobile.ui.designsystem.component.ListCardTitleModel
import org.hisp.dhis.mobile.ui.designsystem.component.TopBar
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarActionIcon
import org.hisp.dhis.mobile.ui.designsystem.component.TopBarType
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberAdditionalInfoColumnState
import org.hisp.dhis.mobile.ui.designsystem.component.state.rememberListCardState
import kotlin.collections.emptyList
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramsScreen(
    onProgramSelected: (ProgramModel) -> Unit,
) {

    val application = LocalContext.current.applicationContext as DHIS2Application

    val factory = ProgramViewModelFactory(
        application.programRepository
    )

    val viewModel: ProgramViewModel = viewModel(
        factory = factory
    )

    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadPrograms()
    }

   Column(
       modifier = Modifier.fillMaxSize()
   ) {
       TopBar(
           modifier = Modifier.fillMaxWidth(),

           type = TopBarType.DEFAULT,
           colors =
               TopAppBarDefaults.topAppBarColors(
                   containerColor = Color(0xFF2196F3),
                   titleContentColor = Color.White,
                   navigationIconContentColor = Color.White,
                   actionIconContentColor = Color.White
               ),

           navigationIcon = {

           },

           actions = {},

           title = {
               Text("Programs")
           })

       Column(
           modifier = Modifier
               .fillMaxSize()
               .padding(24.dp)
       ) {
           when {            // Registration form will be added here.


               state.loading -> {

                   Text(
                       text = "Loading programs..."
                   )
               }

               state.errorMessage != null -> {

                   Text(
                       text = state.errorMessage ?: "Unknown error"
                   )
               }

               else -> {

                   LazyColumn(
                       verticalArrangement = Arrangement.spacedBy(12.dp)
                   ) {

                       items(
                           items = state.programList, key = { it.id }) { program ->
                           val additionalInfoState = rememberAdditionalInfoColumnState(
                               additionalInfoList = emptyList(),
                               syncProgressItem = AdditionalInfoItem(
                                   value = ""
                               )
                           )
                           val cardState = rememberListCardState(
                               title = ListCardTitleModel(
                                   text = program.name
                               ),
                               additionalInfoColumnState = additionalInfoState,
                               description = ListCardDescriptionModel(
                                   text = program.description
                               )
                           )
                           ListCard(
                               modifier = Modifier.fillMaxSize(),
                               listCardState = cardState,
                               onCardClick = {
                                   onProgramSelected(program)
                               }
                           )
                       }
                   }
               }
           }
       }
   }
}