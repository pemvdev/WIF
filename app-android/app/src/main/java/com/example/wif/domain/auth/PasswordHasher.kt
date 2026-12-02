package com.example.wif.domain.auth

import kotlinx.serialization.Serializable

@Serializable
data class PasswordCredential(val userId: String, val salt: String, val hash: String)

interface PasswordHasher {
    fun create(userId: String, password: String): PasswordCredential
    fun matches(password: String, credential: PasswordCredential): Boolean
}

object LocalAccountFixtures {
    val credentials = listOf(
        PasswordCredential(
            "student",
            "a38f2b68770948fed1fc2bba98c6e1e4",
            "f41be3c542693629b809b9fec5ac57a608cb9b9d8cd9b02ecee9a3f7b1e860c9"
        ),
        PasswordCredential(
            "teacher",
            "87d5d831d088c47176f74a2099073590",
            "8474602a343752a50fd9b446a6fa0514250dac772a20b9e83f61a6cdcd7352bd"
        ),
        PasswordCredential(
            "coordinator",
            "0ccfb484c07873f5813388bb8a94e154",
            "975b89bc4cfbb14a0aedb534331195321427b4d480f22cedab162c231a89e9a7"
        ),
        PasswordCredential(
            "cae",
            "3fb159d119578052282fb955665e5abf",
            "04235ce775ec86af59e4129e7eb621ed33e322be97147a2ee57c5d091c59ad4f"
        ),
        PasswordCredential(
            "other-student",
            "dd83a3ef551f6abf5d4884a93d885950",
            "18602dd47991e7fdf7d28efa390d9fad853ca53a8180da4a67e81f89989ced49"
        ),
        PasswordCredential(
            "ads-student",
            "e4efd80d75ddb53b89f7e263c6e0e510",
            "5d2515add38ea082d8853360a486914581bdc27c9fa89522a3390f36a9d726f0"
        )
    )
}
