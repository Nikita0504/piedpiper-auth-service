package com.piedpiper.features.security.features.hashing.repository

import com.piedpiper.features.security.features.hashing.models.SaltedHash

interface HashingRepository {
    fun generateSaltedHash(value: String, saltedLength: Int = 32): SaltedHash
    fun verifySaltedHash(value: String, saltedHash: SaltedHash): Boolean
}