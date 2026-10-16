package com.example.tassty.screen.detailvoucher

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.Resource
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.GetDetailVoucherUseCase
import com.example.core.ui.mapper.toDomain
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.mapToResource
import com.example.tassty.navigation.DetailVoucherDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DetailVoucherViewModel @Inject constructor(
    private val getDetailVoucherUseCase: GetDetailVoucherUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel(){

    val id = DetailVoucherDestination.getId(savedStateHandle)

    val uiState: StateFlow<DetailVoucherUiState> = getDetailVoucherUseCase(voucherId = id).map { response ->
        DetailVoucherUiState(
            resource = response.mapToResource { it.toUiModel() }
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailVoucherUiState()
        )
}