package com.example.projeto.juridico.dto

import com.fasterxml.jackson.annotation.JsonProperty

//Para o login
class LoginRequest(
    @JsonProperty("email")
    val email: String = "",

    @JsonProperty("senha")
    val senha: String =""
)
