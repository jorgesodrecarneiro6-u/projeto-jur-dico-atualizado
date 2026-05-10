package com.example.projeto.juridico.service

import com.example.projeto.juridico.repository.UsuarioRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UsuarioPersonalizadoService(
    private val usuarioRepository: UsuarioRepository
) : UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        println("Buscando no banco o email: $email")// Verifique se o e-mail chega limpo
        val usuario = usuarioRepository.findByEmail(email)
            ?: throw UsernameNotFoundException("Usuário não encontrado com o e-mail: $email")

        // Retornamos um objeto User do Spring Security com os dados do nosso banco
        return User.builder()
            .username(usuario.email)
            .password(usuario.senha) //o hash que o BCrypt vai validar
            .roles(usuario.especializacao.name) // mudar isso depois se tiver níveis de acesso
            .build()
    }
}