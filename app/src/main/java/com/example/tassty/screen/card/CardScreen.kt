package com.example.tassty.screen.card

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.CardUserUiModel
import com.example.tassty.R
import com.example.tassty.component.AddTopAppBar
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.DeleteContent
import com.example.tassty.component.Divider32
import com.example.tassty.component.EmptyCardContent
import com.example.tassty.component.ErrorScreen
import com.example.tassty.component.HeaderTitleScreen
import com.example.tassty.component.ShimmerDebitPaymentCard
import com.example.tassty.component.cardUserVerticalListBlock
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.UserData
import kotlinx.collections.immutable.ImmutableList

@Composable
fun CardScreen(
    onNavigateBack:() -> Unit,
    onNavigateToAddCard : () -> Unit,
    viewModel: CardViewModel = hiltViewModel()
){
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.uiEvent) {
        viewModel.uiEvent.collect { event->
            when(event){
                is CardEvent.ShowMessage -> {
                    Toast.makeText(context,event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    CardContent(
        context = context,
        uiState = uiState,
        onAddClick = onNavigateToAddCard,
        onNavigateBack = onNavigateBack,
        onRemoveCard = viewModel::onSelectedCard,
        onRevealChange = viewModel::onRevealChange
    )

    CustomBottomSheet(
        visible = uiState.isDeleteCardSheetVisible,
        dismissOnClickOutside = false,
        onDismiss = { }
    ) {
        DeleteContent(
            title = R.string.sure_want_to_delete_this_card,
            onDismissClick = viewModel::onDismissDeleteCard,
            onDelete = {
                viewModel.handleDeleteCardById(uiState.selectedCard?:"")
            }
        )
    }
}

@Composable
fun CardContent(
    context: Context,
    uiState: CardUiState,
    onAddClick:()-> Unit,
    onNavigateBack:() -> Unit,
    onRevealChange: (String, Boolean) -> Unit,
    onRemoveCard: (String) -> Unit
) {
    Scaffold(
        containerColor = LocalCustomColors.current.background,
        topBar = {
            AddTopAppBar(
                onAddClick = onAddClick,
                onBackClick = onNavigateBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize().testTag("lazy_card_payment")
                .padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                HeaderTitleScreen(
                    modifier = Modifier.fillMaxWidth()
                        .padding(
                            start = 24.dp,
                            end = 24.dp, top = 24.dp
                        ),
                    title = stringResource(R.string.my_payment_methods)
                )
                Divider32()
            }

            cardSection(
                context = context,
                resource = uiState.cardPayment,
                onRevealChange = onRevealChange,
                onRemoveCard = onRemoveCard
            )
        }
    }
}

fun LazyListScope.cardSection(
    context: Context,
    resource: Resource<ImmutableList<CardUserUiModel>>,
    onRevealChange: (String, Boolean) -> Unit,
    onRemoveCard: (String) -> Unit
) {
    val cardItems = resource.data.orEmpty()
    when{
        resource.data == null -> {}

        resource.isLoading -> {
            items(3){
                Column(Modifier.padding(horizontal = 24.dp)) {
                    ShimmerDebitPaymentCard()
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        resource.errorMessage != null -> {
            item {
                ErrorScreen()
            }
        }

        cardItems.isEmpty() -> {
            item {
                EmptyCardContent()
            }
        }

        else->{
            cardUserVerticalListBlock(
                headerText = context.getString(R.string.card_payment),
                cards = cardItems,
                onRevealChange = onRevealChange,
                onRemoveCard = onRemoveCard
            )
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun CardLightPreview() {
    TasstyTheme{
        CardContent(
            uiState = CardUiState(
                cardPayment = Resource(data = UserData.cardList)
            ),
            onNavigateBack = {},
            onAddClick = {},
            onRevealChange = {_,_->},
            onRemoveCard = {},
            context = LocalContext.current
        )
    }
}


@Preview(showBackground = true, name = "Dark Mode")
@Composable
fun CardDarkPreview(){
    TasstyTheme (darkTheme = true){
        CardContent(
            uiState = CardUiState(
                cardPayment = Resource(data = UserData.cardList)
            ),
            onNavigateBack = {},
            onAddClick = {},
            onRevealChange = {_,_->},
            onRemoveCard = {},
            context = LocalContext.current
        )
    }
}