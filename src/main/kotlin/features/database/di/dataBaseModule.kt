package com.piedpiper.features.database.di

import com.piedpiper.common.Parameters
import com.piedpiper.features.security.features.token.models.RefreshTokens
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.koin.dsl.module

val dataBaseModule = module {
    single<Database> {
        val parameters = Parameters()
        val database = Database.connect(
            url = parameters.POSTGRES_URL,
            driver = "org.postgresql.Driver",
            user = parameters.POSTGRES_USER,
            password = parameters.POSTGRES_PASSWORD,
        )
        transaction(database) {
            SchemaUtils.create(RefreshTokens)
        }
        database
    }
}