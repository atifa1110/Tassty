package com.example.tassty.screen.detailvoucher

import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.DetailVoucherUiModel

data class DetailVoucherUiState(
    val resource : Resource<DetailVoucherUiModel> = Resource()
)