package com.piedpiper.features.security.features.hashing.models

data class SaltedHash (
    val hash: String,
    val salt: String,
)