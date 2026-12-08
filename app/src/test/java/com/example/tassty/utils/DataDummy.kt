package com.example.tassty.utils

import com.example.core.data.model.AppSession
import com.example.core.data.model.AppSettings
import com.example.core.data.model.AuthStatus
import com.example.core.data.model.OrderData
import com.example.core.data.model.UserProfile
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.CartGroup
import com.example.core.domain.model.CartItem
import com.example.core.domain.model.Category
import com.example.core.domain.model.Menu
import com.example.core.domain.model.OtpTimer
import com.example.core.domain.model.Restaurant
import com.example.core.domain.model.Voucher
import com.example.core.ui.model.MenuUiModel
import com.example.tassty.util.ChatData
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.util.OrderPreviewData
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.util.UserData
import com.example.tassty.util.VoucherData
import kotlin.collections.listOf

object DataDummy {

    val cartDomain = OrderPreviewData.cartGroup

    val voucherResponseSuccess = TasstyResponse.Success(
        data = VoucherData.voucherDomain,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val orderResponseSuccess = TasstyResponse.Success(
        data = "ORDER-123",
        meta = Meta(code = 200, status = "success", message = "Order Success")
    )

    val dummyAuthStatus = AppSession(
        appSettings = AppSettings(
            isDarkMode = true,
            isLoggedIn = true
        ),
        user = UserProfile(
            name = "Atifa Fiorenza",
            email = "atifa@example.com",
            profileImage = "https://photo.url"
        ),
    )

    val logoutResponseSuccess = TasstyResponse.Success(
        data = "Logout Success",
        meta = Meta(code = 200, status = "success", message = "")
    )

    val logoutResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Logout Failed")
    )

    val loginResponseSuccess = TasstyResponse.Success(
        data = "Login Success",
        meta = Meta(code = 200, status = "success", message = "")
    )

    val loginResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Login Failed")
    )

    val registerResponseSuccess = TasstyResponse.Success(
        data = OtpTimer(300,60),
        meta = Meta(code = 200, status = "success", message = "Register Success")
    )

    val registerResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Email address is already in used!")
    )

    val verificationResponseSuccess = TasstyResponse.Success(
        data = "Verification Success",
        meta = Meta(code = 200, status = "success", message = "Verification Success")
    )

    val verificationResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Verification failed")
    )

    val resendResponseSuccess = TasstyResponse.Success(
        data = "Resend Success",
        meta = Meta(code = 200, status = "success", message = "Resend Success")
    )

    val resendResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Resend failed")
    )

    val resetResponseSuccess = TasstyResponse.Success(
        data = "Reset Success",
        meta = Meta(code = 200, status = "success", message = "Reset Success")
    )

    val resetResponseFailed = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Reset failed")
    )

    val categoryResponseSuccess = TasstyResponse.Success(
        data = RestaurantPreviewData.category,
        meta = Meta(code = 200, status = "success", message = "Get Categories Success")
    )

    val errorResponse = TasstyResponse.Error(
        meta = Meta(code = 400, status = "error", message = "Network Error")
    )

    val menuResponseSuccess = TasstyResponse.Success(
        data = MenuPreviewData.menus,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val restResponseSuccess = TasstyResponse.Success(
        data = RestaurantPreviewData.restaurants,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val refreshResponseSuccess = TasstyResponse.Success(
        data = "Success",
        meta = Meta(code = 200, status = "success", message = "")
    )

    val cardDeleteeResponse = TasstyResponse.Success(
        data = "Card deleted successfully",
        meta = Meta(code = 200, status = "success", message = "")
    )

    val cardResponseSuccess = TasstyResponse.Success(
        data = UserData.cards,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val searchResponse = TasstyResponse.Success(
        data = RestaurantPreviewData.restaurantWithMenu,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val filterResponse = TasstyResponse.Success(
        data = UserData.allFilter,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val addressResponse = TasstyResponse.Success(
        data = UserData.addressesDomain,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val chatResponse = TasstyResponse.Success(
        data = ChatData.chatsModel,
        meta = Meta(code = 200, status = "success", message = "")
    )

    val notificationResponse = TasstyResponse.Success(
        data = ChatData.notificationModel,
        meta = Meta(code = 200, status = "success", message = "")
    )
}
