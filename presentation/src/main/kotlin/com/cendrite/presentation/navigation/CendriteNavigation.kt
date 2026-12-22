package com.cendrite.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cendrite.presentation.features.link.LinkScreen
import com.cendrite.presentation.features.link.LinkState
import com.cendrite.presentation.features.recover.RecoverScreen
import com.cendrite.presentation.features.recover.RecoverViewModel
import com.cendrite.presentation.features.signup.SignupScreen
import com.cendrite.presentation.features.signup.SignupState
import com.cendrite.presentation.features.startup.StartupScreen

@Composable
fun CendriteNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = StartupRoute) {
        composable<StartupRoute> {
            StartupScreen(
                onFinished = {
                    navController.navigate(SignupRoute) { popUpTo<StartupRoute> { inclusive = true } }
                },
            )
        }
        composable<SignupRoute> {
            SignupScreen(
                state = SignupState(),
                onChooseUsername = {},
                onPhraseSaved = {},
                onConfirm = {},
                onStepBack = {},
                onLink = { navController.navigateFromSignup(LinkRoute) },
                onRecover = { navController.navigateFromSignup(RecoverRoute) },
            )
        }
        composable<RecoverRoute> {
            val viewModel = hiltViewModel<RecoverViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            RecoverScreen(
                state = state,
                onWordsChange = viewModel::setWords,
                onRecover = viewModel::recover,
                onLink = { navController.navigateFromSignup(LinkRoute) },
                onBack = { navController.popBackStack<SignupRoute>(inclusive = false) },
            )
        }
        composable<LinkRoute> {
            LinkScreen(
                state = LinkState(),
                onSubmit = {},
                onCancel = {},
                onRecover = { navController.navigateFromSignup(RecoverRoute) },
                onBack = { navController.popBackStack<SignupRoute>(inclusive = false) },
            )
        }
    }
}

private fun <T : Any> NavController.navigateFromSignup(route: T) {
    navigate(route) {
        popUpTo<SignupRoute>()
        launchSingleTop = true
    }
}
