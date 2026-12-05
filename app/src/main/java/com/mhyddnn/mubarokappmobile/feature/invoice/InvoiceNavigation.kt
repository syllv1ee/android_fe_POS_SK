
package com.mhyddnn.mubarokappmobile.feature.invoice

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mhyddnn.mubarokappmobile.feature.invoice.ui.InvoiceDetailScreen
import com.mhyddnn.mubarokappmobile.feature.invoice.ui.InvoiceFormScreen
import com.mhyddnn.mubarokappmobile.feature.invoice.ui.InvoiceListScreen
import kotlinx.serialization.Serializable

object InvoiceRoutes {

    @Serializable
    data object Index

    @Serializable
    data object Create

    @Serializable
    data class Detail(val id: Int)
}

fun NavGraphBuilder.invoiceGraph(
    navController: NavHostController,
) {
    val onBack: () -> Unit = {
        navController.popBackStack()
    }

    composable<InvoiceRoutes.Index> {
        InvoiceListScreen(
            onBack = onBack,
            onInvoiceClick = { id ->
                navController.navigate(InvoiceRoutes.Detail(id))
            },
            onAddClick = {
                navController.navigate(InvoiceRoutes.Create)
            },
        )
    }

    composable<InvoiceRoutes.Create> {
        InvoiceFormScreen(
            onBack = onBack,
            onCreated = {
                navController.navigate(InvoiceRoutes.Index) {
                    popUpTo<InvoiceRoutes.Index> {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            },
        )
    }

    composable<InvoiceRoutes.Detail> { backStackEntry ->
        val route = backStackEntry.toRoute<InvoiceRoutes.Detail>()

        InvoiceDetailScreen(
            invoiceId = route.id,
            onBack = onBack,
        )
    }
}
