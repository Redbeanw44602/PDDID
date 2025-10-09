package io.github.redbeanw44602.pddid.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import io.github.redbeanw44602.pddid.R
import io.github.redbeanw44602.pddid.data.CodeType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeView(viewModel: HomeViewModel = viewModel()) {
    val uiState = viewModel.uiState
    var bottomSheetShowing by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = when (uiState) {
                    HomeState.NotLoggedIn -> "Log in to view your ID code"
                    HomeState.FetchingCode -> "Fetching your ID code..."
                    HomeState.GeneratingImage -> "Generating image..."
                    HomeState.CodeReady -> "This code will expire at 14:17"
                    is HomeState.Error -> "Error: ${uiState.message}"
                    else -> ""
                },
                style = MaterialTheme.typography.headlineSmall
            )

            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                when (uiState) {
                    HomeState.NotLoggedIn -> Icon(
                        imageVector = if (viewModel.codeType == CodeType.QR_CODE)
                            Icons.Default.QrCode2
                        else ImageVector.vectorResource(R.drawable.barcode_24px),
                        contentDescription = null,
                        modifier = Modifier.size(250.dp),
                        tint = ComposeColor.LightGray
                    )

                    HomeState.CodeReady -> viewModel.imageBitmap?.let {
                        Image(
                            bitmap = it,
                            contentDescription = "ID code",
                            modifier = Modifier
                                .width(viewModel.imageWidth.dp)
                                .height(viewModel.imageHeight.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    HomeState.FetchingCode,
                    HomeState.GeneratingImage -> CircularProgressIndicator()

                    is HomeState.Error -> Text("Failed to load code", color = ComposeColor.Red)
                    else -> {}
                }
            }

            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    FloatingToolbarDefaults.StandardFloatingActionButton(onClick = {
                        viewModel.refetchCode()
                    }) {
                        Icon(Icons.Filled.Refresh, "Refresh")
                    }
                },
                content = {
                    IconButton(onClick = {
                        when (uiState) {
                            HomeState.NotLoggedIn -> bottomSheetShowing = true
                            else -> viewModel.logout()
                        }
                    }) {
                        Icon(
                            imageVector = when (uiState) {
                                HomeState.NotLoggedIn -> Icons.AutoMirrored.Outlined.Login
                                else -> Icons.AutoMirrored.Outlined.Logout
                            },
                            contentDescription = null
                        )
                    }

                    IconButton(onClick = { viewModel.toggleCodeType() }) {
                        Icon(
                            imageVector = if (viewModel.codeType == CodeType.QR_CODE)
                                ImageVector.vectorResource(R.drawable.barcode_24px)
                            else Icons.Default.QrCode2,
                            contentDescription = "Toggle code type"
                        )
                    }

                    IconButton(onClick = { /* Info dialog or navigation */ }) {
                        Icon(Icons.Outlined.Info, contentDescription = "Info")
                    }
                }
            )
        }
    }

    if (bottomSheetShowing) {
        ModalBottomSheet(
            onDismissRequest = { bottomSheetShowing = false },
            sheetState = bottomSheetState
        ) {
            Box(modifier = Modifier.fillMaxHeight(0.7f)) {
                LoginWebView(
                    onLogin = {
                        bottomSheetShowing = false
                        viewModel.login()
                    }
                )
            }
        }
    }
}