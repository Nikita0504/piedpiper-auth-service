package com.piedpiper.features.security.features.hashing.services

import com.piedpiper.features.security.features.hashing.models.SaltedHash
import com.piedpiper.features.security.features.hashing.repository.HashingRepository
import org.apache.commons.codec.binary.Hex
import org.apache.commons.codec.digest.DigestUtils
import java.security.SecureRandom

class SHA256HashingService: HashingRepository {
    override fun generateSaltedHash(value: String, saltedLength: Int): SaltedHash {
        val salt = SecureRandom.getInstance("SHA1PRNG").generateSeed(saltedLength)
        val saltAsHex: String = Hex.encodeHexString(salt)
        val hash = DigestUtils.sha256Hex(saltAsHex + value)
        return SaltedHash(
            hash = hash,
            salt = saltAsHex,
        )
    }

    override fun verifySaltedHash(value: String, saltedHash: SaltedHash): Boolean {
        return DigestUtils.sha256Hex(saltedHash.salt + value) == saltedHash.hash
    }
}