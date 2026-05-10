package com.example.projeto.juridico.dto

data class LoginResponse(
    val usuarioId: java.util.UUID?,
    val email: String,
    val nome: String,
    val mensagem: String = "Login realizado com sucesso"
)
