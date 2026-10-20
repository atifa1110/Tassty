package com.example.core.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LocationDataStore

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DatabasePassphrase

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearchDataStore