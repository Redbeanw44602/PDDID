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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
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
    var loginPromptDialogShowing by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when (uiState) {
                        HomeState.NotLoggedIn -> "All set! Just waiting for..."
                        HomeState.FetchingCode -> "Fetching your ID code..."
                        HomeState.GeneratingImage -> "Generating image..."
                        HomeState.CodeReady -> "ID code is ready!"
                        is HomeState.Error -> uiState.message
                        else -> ""
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = when (uiState) {
                        HomeState.NotLoggedIn -> "login to get your ID code"
                        HomeState.FetchingCode,
                        HomeState.GeneratingImage -> "please wait"
                        HomeState.CodeReady -> "will expire at 12:07"
                        is HomeState.Error -> uiState.message
                        else -> ""
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }


            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                when (uiState) {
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

                    else -> Icon(
                        imageVector = if (viewModel.codeType == CodeType.QR_CODE)
                            Icons.Default.QrCode2
                        else ImageVector.vectorResource(R.drawable.barcode_24px),
                        contentDescription = null,
                        modifier = Modifier.size(250.dp),
                        tint = Color.LightGray
                    )
                }
            }

            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    SimpleFAB(
                        image = Icons.Filled.Refresh,
                        description = "Refresh"
                    ) {
                        if (uiState == HomeState.NotLoggedIn)
                            loginPromptDialogShowing = true
                        else viewModel.refetchCode()
                    }
                },
                content = {
                    when (uiState) {
                        HomeState.NotLoggedIn -> {
                            SimpleIconButton(
                                image = Icons.AutoMirrored.Outlined.Login,
                                description = "Login"
                            ) { bottomSheetShowing = true }
                        }
                        else -> {
                            SimpleIconButton(
                                image = Icons.AutoMirrored.Outlined.Logout,
                                description = "Logout"
                            ) {
                                if (uiState == HomeState.NotLoggedIn)
                                    loginPromptDialogShowing = true
                                else viewModel.logout()
                            }
                        }
                    }

                    SimpleIconButton(
                        image = if (viewModel.codeType == CodeType.QR_CODE)
                            ImageVector.vectorResource(R.drawable.barcode_24px)
                        else Icons.Default.QrCode2,
                        description = "Toggle code type"
                    ) {
                        if (uiState == HomeState.NotLoggedIn)
                            loginPromptDialogShowing = true
                        else viewModel.toggleCodeType()
                    }

                    SimpleIconButton(
                        image = Icons.Outlined.Info,
                        description = "More information"
                    ) {
                        if (uiState == HomeState.NotLoggedIn)
                            loginPromptDialogShowing = true
                        else { /*TODO*/ }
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
            Box(modifier = Modifier.fillMaxHeight(0.65f)) {
                LoginWebView(
                    onLogin = {
                        bottomSheetShowing = false
                        viewModel.login()
                    }
                )
            }
        }
    }

    if (loginPromptDialogShowing) {
        LoginPromptDialog(
            onDismiss = { loginPromptDialogShowing = false },
            onLoginClick = {
                loginPromptDialogShowing = false
                bottomSheetShowing = true
            }
        )
    }
}

@Composable
fun LoginPromptDialog(
    onDismiss: () -> Unit,
    onLoginClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Login Required")
        },
        text = {
            Text("The requested operation requires you to be logged in.")
        },
        confirmButton = {
            TextButton(onClick = onLoginClick) {
                Text("Login")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
private fun SimpleIconButton(
    image: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    SimpleTooltipBox(
        description = description
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = image,
                contentDescription = description
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SimpleFAB(
    image: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    SimpleTooltipBox(
        description = description
    ) {
        FloatingToolbarDefaults.StandardFloatingActionButton(
            onClick = onClick
        ) {
            Icon(
                imageVector = image,
                contentDescription = description
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTooltipBox(
    description: String,
    content: @Composable () -> Unit
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
            TooltipAnchorPosition.Above,
            4.dp
        ),
        tooltip = {
            PlainTooltip { Text(description) }
        },
        state = rememberTooltipState(),
        content = content
    )
}