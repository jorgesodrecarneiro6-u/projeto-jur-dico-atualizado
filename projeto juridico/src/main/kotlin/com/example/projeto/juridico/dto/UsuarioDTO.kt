package com.example.projeto.juridico.dto

import com.example.projeto.juridico.model.Especializacao

data class UsuarioDTO(
    val nome: String,
    val email: String,
    val senha: String,
    val especializacao: Especializacao

)
