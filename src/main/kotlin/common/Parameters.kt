package com.piedpiper.common

data class Parameters(
    val DATABASE: String = System.getenv("DATABASE") ?: "PiedPiperBase",
    val JWT_SECRET: String = System.getenv("JWT_SECRET") ?: "nikita0504"
)