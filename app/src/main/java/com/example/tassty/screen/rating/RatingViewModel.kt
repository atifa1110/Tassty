package com.example.tassty.screen.rating

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CreateReviewDriverUseCase
import com.example.core.domain.usecase.CreateReviewMenuUseCase
import com.example.core.domain.usecase.CreateReviewRestaurantUseCase
import com.example.tassty.RatingType
import com.example.tassty.navigation.RatingDestination
import com.example.tassty.navigation.RatingNavArg
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.reflect.typeOf

@HiltViewModel
class RatingViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val createReviewRestaurantUseCase: CreateReviewRestaurantUseCase,
    private val createReviewMenuUseCase: CreateReviewMenuUseCase,
    private val createReviewDriverUseCase: CreateReviewDriverUseCase,
) : ViewModel(){

    val ratingData: RatingNavArg = RatingDestination.getRatingData(savedStateHandle)

    private val _uiEffect = Channel<RatingEvent>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    private val _uiState = MutableStateFlow(RatingUiState(
        restaurantName = ratingData.ratingType.title,
        orderId = ratingData.orderId,
        orderNumber = ratingData.orderNumber,
        menuId = ratingData.menuId,
        restaurantId = ratingData.restaurantId,
        driverId = ratingData.driverId,
        name = ratingData.name,
        imageUrl = ratingData.imageUrl,
        type = ratingData.ratingType,
        createdAt = ratingData.createdAt
    ))
    val uiState = _uiState.asStateFlow()

    fun onRatingChanged(rating:Int){
        _uiState.update { it.copy(rating = rating, isButtonEnabled = rating>0) }
    }

    fun onSelectedChanged(tag: String){
        _uiState.update { currentState->
            val currentTags = currentState.selectedTags
            val newTags = if(currentTags.contains(tag)){
                currentTags - tag
            }else{
                currentTags + tag
            }

            currentState.copy(selectedTags = newTags)
        }
    }

    fun onFeedbackChanged(text: String){
        _uiState.update {
            it.copy(feedback = text) }
    }

    fun onSubmitRating(){
        val type = _uiState.value.type

        if(type == RatingType.MENU){
            onCreateReviewMenu()
        } else if(type == RatingType.RESTAURANT){
            onCreateReviewRestaurant()
        } else{
            onCreateReviewDriver()
        }
    }

    fun onCreateReviewMenu() = viewModelScope.launch {
        val state = _uiState.value
        val tags = state.selectedTags.joinToString(",")

        createReviewMenuUseCase(
            orderItemId = state.menuId,
            rating = state.rating,
            tags = tags,
            comment = state.feedback
        ).collect { result->
            when(result){
                is TasstyResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.ShowMessage(result.meta.message))
                }
                is TasstyResponse.Loading ->{
                    _uiState.update { it.copy(isLoading = true) }
                }
                is TasstyResponse.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.NavigateBack(message = result.data?:"", type = RatingType.MENU,
                         menuId = state.menuId)
                    )
                }
            }
        }
    }

    fun onCreateReviewRestaurant() = viewModelScope.launch {
        val state = _uiState.value

        createReviewRestaurantUseCase(
            orderId = state.orderId, restaurantId = state.restaurantId,
            rating = state.rating, comment = state.feedback
        ).collect { result->
            when(result){
                is TasstyResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.ShowMessage(result.meta.message))
                }
                is TasstyResponse.Loading ->{
                    _uiState.update { it.copy(isLoading = true) }
                }
                is TasstyResponse.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.NavigateBack(message = result.data?:"", type = RatingType.RESTAURANT, menuId = ""))
                }
            }
        }
    }

    fun onCreateReviewDriver() = viewModelScope.launch {
        val state = _uiState.value
        Log.d("RatingViewModel", "DriverId: ${state.driverId}")
        createReviewDriverUseCase(
            orderId = state.orderId, driverId = state.driverId,
            rating = state.rating, comment = state.feedback
        ).collect { result->
            when(result){
                is TasstyResponse.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.ShowMessage(result.meta.message))
                }
                is TasstyResponse.Loading ->{
                    _uiState.update { it.copy(isLoading = true) }
                }
                is TasstyResponse.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEffect.send(RatingEvent.NavigateBack(message = result.data?:"", type = RatingType.DRIVER, menuId = ""))
                }
            }
        }
    }
}