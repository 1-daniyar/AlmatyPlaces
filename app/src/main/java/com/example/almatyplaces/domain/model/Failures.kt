package com.example.almatyplaces.domain.model

enum class AuthFailure { WeakPassword, InvalidCredentials, EmailInUse, Network, Unknown }

class AuthException(val failure: AuthFailure, cause: Throwable? = null) : Exception(cause)

enum class LocationFailure { NoPermission, Unavailable, CityNotFound, Network, Unknown }

class LocationException(val failure: LocationFailure, cause: Throwable? = null) : Exception(cause)
