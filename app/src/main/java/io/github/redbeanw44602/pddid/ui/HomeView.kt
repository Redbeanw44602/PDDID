package io.github.redbeanw44602.pddid.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import io.github.redbeanw44602.pddid.util.getAccessToken

import kotlinx.coroutines.delay

import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeView(viewModel: HomeViewModel = viewModel()) {
    val uiState = viewModel.uiState
    var bottomSheetShowing by rememberSaveable { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var loginPromptDialogShowing by rememberSaveable { mutableStateOf(false) }
    var moreInformationDialogShowing by rememberSaveable { mutableStateOf(false) }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            SimpleFadeInAnimation(
                targetState = uiState
            ) { state ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when (state) {
                            HomeState.NotLoggedIn -> "All set! Just waiting for..."
                            HomeState.FetchingCode -> "Fetching your ID code..."
                            HomeState.GeneratingImage -> "Generating image..."
                            HomeState.CodeReady -> "ID code is ready!"
                            is HomeState.Error -> "Something went wrong..."
                            else -> ""
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = when (state) {
                            HomeState.NotLoggedIn -> "login to get your ID code"
                            HomeState.FetchingCode,
                            HomeState.GeneratingImage -> "please wait"
                            HomeState.CodeReady -> "valid until ${viewModel.expiryTimeStr()}"
                            is HomeState.Error -> "unable to fetch ID code"
                            else -> ""
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            SimpleFadeInAnimation(
                targetState = uiState
            ) { state ->
                Box(
                    modifier = Modifier.size(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (state) {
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
                        else moreInformationDialogShowing = true
                    }
                }
            )
        }
    }

    AutoRefreshTimer(viewModel)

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

    if (moreInformationDialogShowing) {
        MoreInformationDialog(
            model = viewModel,
            onDismiss = { moreInformationDialogShowing = false }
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
fun AutoRefreshTimer(
    model: HomeViewModel
) {
    LaunchedEffect(Unit) {
        while (true) {
            if (model.codeInstance != null
                && LocalDateTime.now().isAfter(model.codeInstance!!.expiryTime)) {
                model.refetchCode()
            }
            delay(1000L)
        }
    }
}

@Composable
fun MoreInformationDialog(
    model: HomeViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        title = {
            Text("More Information")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "PDDAccessToken",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(getAccessToken() ?: "NULL")
                Text(
                    text = "PlainCode",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(model.codeInstance?.code ?: "NULL")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("I got it")
            }
        }
    )
}

@Composable
private fun <S> SimpleFadeInAnimation(
    targetState: S,
    content: @Composable() AnimatedContentScope.(targetState: S) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(100))
        },
        content = content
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