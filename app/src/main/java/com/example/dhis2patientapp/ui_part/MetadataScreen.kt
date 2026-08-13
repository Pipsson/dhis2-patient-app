package com.example.dhis2patientapp.ui_part

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dhis2patientapp.DHIS2Application
import com.example.dhis2patientapp.viewmodels.metadata.MetadataDownloadStatus
import com.example.dhis2patientapp.viewmodels.metadata.MetadataDownloadViewModel
import com.example.dhis2patientapp.viewmodels.metadata.MetadataViewModelFactory
import kotlinx.coroutines.delay
import org.hisp.dhis.mobile.ui.designsystem.component.ProgressIndicator
import org.hisp.dhis.mobile.ui.designsystem.component.ProgressIndicatorType

@Composable
fun MetadataScreen(
    onCompleted: () -> Unit
) {
    val application =
        LocalContext.current.applicationContext as DHIS2Application

    val factory = MetadataViewModelFactory(
        application.metadataRepository
    )

    val viewModel: MetadataDownloadViewModel = viewModel(
        factory = factory
    )
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.downloadMetadata()
    }

    LaunchedEffect(state.status) {
        if (state.status == MetadataDownloadStatus.COMPLETED) {
            delay(3000)
            onCompleted()
        }
    }
    LaunchedEffect(state.status) {

        Log.d("MetadataScreen", "Status = ${state.status}")

        if (state.status == MetadataDownloadStatus.COMPLETED) {
            delay(3000)
            onCompleted()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        when (state.status) {

            MetadataDownloadStatus.PREPARING -> {

                Text("Preparing metadata...")

                ProgressIndicator(
                    type = ProgressIndicatorType.CIRCULAR,
                    progress = null
                )
            }

            MetadataDownloadStatus.DOWNLOADING -> {

                Text("Downloading metadata")

                ProgressIndicator(
                    type = ProgressIndicatorType.CIRCULAR,
                    progress = state.progress.toFloat() / 100f
                )

                Text("${state.progress.toInt()} %")

                Text(state.currentMetadata)

            }

            MetadataDownloadStatus.COMPLETED -> {

                Text("Metadata download completed.")

            }

            MetadataDownloadStatus.ERROR -> {

                Text(
                    text = state.errorMessage ?: "Unknown error"
                )

            }
        }
    }
}