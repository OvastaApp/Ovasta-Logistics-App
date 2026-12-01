package com.ovasta.logisticsapp.presentation.profile.presentation

import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.arrow_narrow_left
import com.ovasta.logisticsapp.shared.resources.break_requests
import com.ovasta.logisticsapp.shared.resources.charge
import com.ovasta.logisticsapp.shared.resources.ic_logout
import com.ovasta.logisticsapp.shared.resources.ic_profile
import com.ovasta.logisticsapp.shared.resources.language
import com.ovasta.logisticsapp.shared.resources.leave_requests
import com.ovasta.logisticsapp.shared.resources.logout
import com.ovasta.logisticsapp.shared.resources.profile
import com.ovasta.logisticsapp.shared.resources.profile_image
import com.ovasta.logisticsapp.shared.resources.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray500
import com.ovasta.logisticsapp.base.Gray600
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.components.sharedComposable.LocalNavigator
import com.ovasta.logisticsapp.base.local.AppLanguage
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.base.smNormal
import com.ovasta.logisticsapp.presentation.nav.BreakRequests
import com.ovasta.logisticsapp.presentation.nav.Charge
import com.ovasta.logisticsapp.presentation.nav.LeaveRequests
import com.ovasta.logisticsapp.presentation.nav.Wallet
import com.ovasta.logisticsapp.presentation.profile.presentation.components.LanguageBottomSheet
import com.ovasta.logisticsapp.presentation.profile.presentation.components.LogoutDialog
import com.ovasta.logisticsapp.base.ext.sdp

@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val viewState by viewModel.viewState.collectAsState()
    val navigator = LocalNavigator.current

    BaseScreen(viewModel = viewModel) {
        ProfileContent(
            viewState = viewState,
            onChargeClick = { navigator.push(Charge) },
            onWalletClick = { navigator.push(Wallet) },
            onLanguageSelected = viewModel::changeLanguage,
            onLogoutConfirmed = viewModel::logout,
            onLeaveRequestsClick = { navigator.push(LeaveRequests) },
            onBreakRequestsClick = { navigator.push(BreakRequests) }
        )
    }
}

@Composable
fun ProfileContent(
    viewState: ProfileViewState,
    onChargeClick: () -> Unit,
    onWalletClick: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onLogoutConfirmed: () -> Unit,
    onLeaveRequestsClick: () -> Unit = {},
    onBreakRequestsClick: () -> Unit = {}
) {
    var isLogoutDialogVisible by rememberSaveable { mutableStateOf(false) }
    var isLanguageSheetVisible by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenteredTextAppBar(
                title = stringResource(Res.string.profile),
                showBackButton = false,
                actions = {
                    IconButton(onClick = { isLogoutDialogVisible = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_logout),
                            contentDescription = stringResource(Res.string.logout),
                            tint = Color.Black,
                            modifier = Modifier.size(24.sdp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Gray100)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.sdp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.sdp))

            ProfileImagePlaceholder()

            Spacer(modifier = Modifier.height(12.sdp))

            if (viewState.agentName.isNotBlank()) {
                Text(
                    text = viewState.agentName,
                    style = smNormal,
                    color = Gray600,
                    textAlign = TextAlign.Center
                )
            }

            if (viewState.phoneNumber.isNotBlank()) {
                // Keep the number left-to-right in Arabic so a leading "+" stays in front
                Text(
                    text = viewState.phoneNumber,
                    style = smNormal.copy(textDirection = TextDirection.Ltr),
                    color = Gray600
                )
            }

            Spacer(modifier = Modifier.height(20.sdp))

            if (viewState.isOutsource == true) {
                ProfileItemCard(
                    title = stringResource(Res.string.charge),
                    onClick = onChargeClick
                )

                Spacer(modifier = Modifier.height(10.sdp))

                ProfileItemCard(
                    title = stringResource(Res.string.wallet),
                    onClick = onWalletClick
                )

                Spacer(modifier = Modifier.height(10.sdp))
            } else if (viewState.isOutsource == false) {
                ProfileItemCard(
                    title = stringResource(Res.string.leave_requests),
                    onClick = onLeaveRequestsClick
                )

                Spacer(modifier = Modifier.height(10.sdp))

                ProfileItemCard(
                    title = stringResource(Res.string.break_requests),
                    onClick = onBreakRequestsClick
                )

                Spacer(modifier = Modifier.height(10.sdp))
            }

            ProfileItemCard(
                title = stringResource(Res.string.language),
                value = stringResource(viewState.language.nameRes),
                onClick = { isLanguageSheetVisible = true }
            )

            Spacer(modifier = Modifier.height(20.sdp))
        }
    }

    if (isLanguageSheetVisible) {
        LanguageBottomSheet(
            currentLanguage = viewState.language,
            onConfirm = { language ->
                isLanguageSheetVisible = false
                onLanguageSelected(language)
            },
            onDismiss = { isLanguageSheetVisible = false }
        )
    }

    LogoutDialog(
        isVisible = isLogoutDialogVisible,
        onConfirm = {
            isLogoutDialogVisible = false
            onLogoutConfirmed()
        },
        onDismiss = { isLogoutDialogVisible = false }
    )
}

// Placeholder until the agent's profile image is available
@Composable
private fun ProfileImagePlaceholder() {
    Box(
        modifier = Modifier
            .size(70.sdp)
            .clip(CircleShape)
            .background(Base_white),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_profile),
            contentDescription = stringResource(Res.string.profile_image),
            tint = Gray500,
            modifier = Modifier.size(36.sdp)
        )
    }
}

@Composable
private fun ProfileItemCard(title: String, value: String? = null, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Base_white),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.sdp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = smMedium, color = Gray600)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value != null) {
                    Text(text = value, style = smMedium, color = Primary)
                    Spacer(modifier = Modifier.width(8.sdp))
                }
                // The back arrow flipped, so it points forward in both LTR and RTL
                Icon(
                    painter = painterResource(Res.drawable.arrow_narrow_left),
                    contentDescription = null,
                    tint = Gray600,
                    modifier = Modifier.scale(scaleX = -1f, scaleY = 1f)
                )
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun ProfileContentPreview() {
    ProfileContent(
        viewState = ProfileViewState(
            agentName = "Ahmed Hassan",
            phoneNumber = "01012345678",
            isOutsource = true
        ),
        onChargeClick = {},
        onWalletClick = {},
        onLanguageSelected = {},
        onLogoutConfirmed = {}
    )
}
