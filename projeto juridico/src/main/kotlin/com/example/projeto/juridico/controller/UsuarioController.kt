package com.example.projeto.juridico.controller

import com.example.projeto.juridico.dto.LoginRequest
import com.example.projeto.juridico.dto.LoginResponse
import com.example.projeto.juridico.dto.UsuarioDTO
import com.example.projeto.juridico.model.Usuario
import com.example.projeto.juridico.repository.UsuarioRepository
import com.example.projeto.juridico.service.UsuarioService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService,
    private val repository: UsuarioRepository
) {
     //Cadastro
    @PostMapping("/cadastro")
    fun criarUsuario(@RequestBody usuarioDTO: UsuarioDTO) =
        ResponseEntity.ok(usuarioService.cadastrarUsuario(usuarioDTO))

    //Login
    @PostMapping("/login")
    fun loginUsuario(@RequestBody loginRequest: LoginRequest, ): ResponseEntity<Any> {

        return try {
            val LoginResponse = usuarioService.loginUsuario(
                email = loginRequest.email,
                senhaPura = loginRequest.senha,

            )
            ResponseEntity.ok(LoginResponse)

        } catch (e: Exception) {
            // Retorna 401 se a senha estiver errada ou o usuário não existir
            ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos")
        }


    }

}
