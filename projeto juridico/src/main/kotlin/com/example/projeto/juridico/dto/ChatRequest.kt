package com.example.projeto.juridico.dto

import java.util.UUID

data class ChatRequest(
    val sessaoId: UUID? = null,
    val mensagem: String = ""
)
