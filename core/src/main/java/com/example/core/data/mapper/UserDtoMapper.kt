package com.example.core.data.mapper

import com.example.core.data.model.AuthDto
import com.example.core.data.model.DriverDto
import com.example.core.data.model.UserAddressDto
import com.example.core.data.model.UserDto
import com.example.core.data.model.UserSubscriptionDto
import com.example.core.domain.model.AddressType
import com.example.core.domain.model.AuthUser
import com.example.core.domain.model.Driver
import com.example.core.domain.model.MembershipTier
import com.example.core.domain.model.OtpTimer
import com.example.core.domain.model.User
import com.example.core.domain.model.UserAddress
import com.example.core.domain.model.UserSubscription
import com.example.core.utils.DateFormatter

fun AuthDto.toDomain() : AuthUser {
    return AuthUser(
        userId = this.userId?:"",
        accessToken = this.accessToken?:"",
        refreshToken = this.refreshToken?:"",
        streamToken = this.streamToken?:"",
        name = this.name?:"",
        profileImage = this.profileImage?:"",
        addressName = this.addressName?:""
    )
}

fun AuthDto.toDomainOtp() : OtpTimer {
    return OtpTimer(
        expireIn = this.expiresIn?:0,
        resendAvailableIn = this.resendAvailableIn?:0
    )
}


fun UserAddressDto.toDomain() = UserAddress(
    id = this.id,
    fullAddress = this.fullAddress,
    addressName = this.addressName?:"",
    landmarkDetail =  this.landmarkDetail?:"",
    latitude = this.latitude,
    longitude = this.longitude,
    addressType = AddressType.valueOf(this.addressType?:"PERSONAL"),
    isPrimary = this.isPrimary
)

fun UserDto.toDomain() = User(
    id = this.id,
    email = this.email,
    name = this.name,
    phoneNumber = this.phoneNumber,
    profileImage = this.profileImage,
    points = this.points,
    membershipTier = MembershipTier.valueOf(this.membershipTier),
    categoryIds = this.categoryIds.map { it.toDomain() }
)

fun DriverDto.toDomain() : Driver {
    return Driver(
        id = this.id,
        name = this.name,
        rating = this.rating,
        profileImage = this.profileImage
    )
}

fun UserSubscriptionDto.toDomain() = UserSubscription (
    id = this.id,
    subscriptionId = this.subscriptionId,
    status = this.status,
    isTrial = this.isTrial,
    endDate = DateFormatter.utcToLocalDateTime(this.endDate),
)