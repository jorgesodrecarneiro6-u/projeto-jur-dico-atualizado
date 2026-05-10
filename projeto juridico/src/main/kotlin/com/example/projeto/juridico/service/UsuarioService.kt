package com.example.projeto.juridico.service

import com.example.projeto.juridico.dto.LoginResponse
import com.example.projeto.juridico.dto.UsuarioDTO
import com.example.projeto.juridico.model.Usuario
import com.example.projeto.juridico.repository.UsuarioRepository
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val senhaEnCoder: BCryptPasswordEncoder,
    private val authenticationManager: AuthenticationManager,

    ) {


    fun cadastrarUsuario(usuarioDTO: UsuarioDTO): Usuario {
        val usuario = Usuario(
            nome = usuarioDTO.nome,
            email = usuarioDTO.email,
            senha = senhaEnCoder.encode(usuarioDTO.senha),
            especializacao = usuarioDTO.especializacao
        )
        return usuarioRepository.save(usuario)
    }

    //Login
    fun loginUsuario(email: String, senhaPura: String): LoginResponse  {
        println("Tentando o login para :$email")

        //Cria o token e crdênciais
        val autenticacaoToken = UsernamePasswordAuthenticationToken(email, senhaPura)
        //Realiza a autenticação
        val autenticacaoRealizada = authenticationManager.authenticate(autenticacaoToken)
        //Depois da condição, o usuario é salvo no contexto
        SecurityContextHolder.getContext().authentication = autenticacaoRealizada

        val usuario = usuarioRepository.findByEmail(email) ?: throw Exception()

        return LoginResponse(
            usuarioId = usuario.id,
            email = usuario.email,
            nome = usuario.nome
        )

    }



}





