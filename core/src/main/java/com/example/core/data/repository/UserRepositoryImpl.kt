package com.example.core.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.core.data.mapper.toDomain
import com.example.core.data.source.local.datastore.AppSessionDataStore
import com.example.core.data.source.remote.datasource.UserNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.AddressRequest
import com.example.core.domain.model.CardUser
import com.example.core.domain.model.MembershipTier
import com.example.core.domain.model.User
import com.example.core.domain.model.UserAddress
import com.example.core.domain.model.UserSubscription
import com.example.core.domain.repository.UserRepository
import com.stripe.android.Stripe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userNetworkDataSource: UserNetworkDataSource,
    private val appDataStore: AppSessionDataStore
) : UserRepository{

    override fun getUserAddress(): Flow<TasstyResponse<List<UserAddress>>> = flow {
        emit(TasstyResponse.Loading())
        val response = userNetworkDataSource.getUserAddress()
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val domainList = response.data?.map { it.toDomain() } ?: emptyList()

                val primaryAddress = domainList.find { it.isPrimary } ?: domainList.firstOrNull()

                if (primaryAddress != null) {
                    appDataStore.updateAppSession { currentSession ->
                        currentSession.copy(
                            user = currentSession.user.copy(
                                addressName = primaryAddress.addressName
                            )
                        )
                    }
                }

                emit(TasstyResponse.Success(domainList,response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun deleteUserAddress(addressId: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val response = userNetworkDataSource.deleteUserAddress(addressId)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.meta.message,response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun createUserAddress(request: AddressRequest): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val response = userNetworkDataSource.createUserAddress(request)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.meta.message,response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getUserProfile(): Flow<TasstyResponse<User>> = flow {
        val localAuth = appDataStore.appSession.first()
        if (!localAuth.user.name.isNullOrBlank()) {
            Log.d("ProfileRepo", "Data lokal ditemukan: ${localAuth.user.name}")
            val cachedUser = User(
                id = localAuth.user.userId ?: "",
                name = localAuth.user.name,
                profileImage = localAuth.user.profileImage ?: "",
                phoneNumber = localAuth.user.phone ?: "",
                email = localAuth.user.email ?: "",
                points = localAuth.user.points,
                membershipTier = MembershipTier.valueOf(localAuth.user.membershipTier),
                categoryIds = emptyList()
            )
            emit(TasstyResponse.Success(cachedUser, meta = Meta(200,"Success","")))
        } else {
            Log.d("ProfileRepo", "Data lokal kosong/belum ada, memunculkan loading...")
            emit(TasstyResponse.Loading())
        }

        Log.d("ProfileRepo", "Mulai mengambil data terbaru dari server...")
        val response = userNetworkDataSource.getUserProfile()
        when(response) {
            is TasstyResponse.Success -> {
                val serverUser = response.data?.toDomain()

                Log.d("ProfileRepo", "Berhasil ambil data dari server: ${serverUser?.name}")
                if (serverUser != null) {
                    // Simpan data terbaru dari server ke lokal (AuthDataStore)
                    appDataStore.updateAppSession { currentSession ->
                        currentSession.copy(
                            user = currentSession.user.copy(
                                name = serverUser.name,
                                profileImage = serverUser.profileImage,
                                phone = serverUser.phoneNumber,
                                email = serverUser.email,
                                points = serverUser.points,
                                membershipTier = serverUser.membershipTier.name
                            ),
                        )
                    }
                    Log.d("ProfileRepo", "Data server berhasil disimpan/di-update ke AuthDataStore")
                    emit(TasstyResponse.Success(serverUser, response.meta))
                }
            }
            is TasstyResponse.Error -> {
                Log.e("ProfileRepo", "Gagal mengambil data dari server: ${response.meta.message}")
                if (localAuth.user.name.isNullOrBlank()) {
                    emit(TasstyResponse.Error(response.meta))
                }else {
                    Log.d("ProfileRepo", "Menggunakan data lokal sebagai fallback karena server error.")
                }
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun updateUserProfile(
        name: String,
        phoneNumber: String,
        imageUri: Uri?,
        context: Context
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val response = userNetworkDataSource.updateUserProfile(name,phoneNumber,imageUri,context)

        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val profile = response.data
                appDataStore.updateAppSession{ currentSession ->
                    currentSession.copy(
                        user = currentSession.user.copy(
                            name = profile?.name,
                            profileImage = profile?.profileImage,
                            phone = profile?.phoneNumber
                        )
                    )
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getSetupIntentSecret(): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = userNetworkDataSource.createSetupIntent()
        when (response) {
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.data?.clientSecret ?: "", response.meta))
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)


    override fun saveCardInfo(paymentMethodId: String, color: String, background: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = userNetworkDataSource.saveCardToBackend(paymentMethodId,color,background)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.meta.message,response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getUserCard(): Flow<TasstyResponse<List<CardUser>>> = flow {
        emit(TasstyResponse.Loading())

        val response = userNetworkDataSource.getUserCard()
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.data?.map { it.toDomain() },response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun deleteUserCard(cardId: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val response = userNetworkDataSource.deleteUserCard(cardId)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> emit(TasstyResponse.Success(response.meta.message,response.meta))
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getUserSubscription(): Flow<TasstyResponse<UserSubscription>> = flow {
        emit(TasstyResponse.Loading())

        val result = userNetworkDataSource.getUserSubscription()
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                result.data?.toDomain() ,result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }.flowOn(Dispatchers.IO)

}