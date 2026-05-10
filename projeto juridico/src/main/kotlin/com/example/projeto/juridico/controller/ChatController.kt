package com.example.projeto.juridico.controller

import com.example.projeto.juridico.dto.ChatRequest
import com.example.projeto.juridico.repository.UsuarioRepository
import com.example.projeto.juridico.service.ChatService
import kotlinx.coroutines.reactor.asFlux
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import reactor.core.publisher.Flux
import java.security.Principal

@RestController
@RequestMapping("/api/chat")
class ChatController(
    private val chatService: ChatService,
    private val usuarioRepository: UsuarioRepository
) {
    //@GetMapping("/enviar", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @PostMapping("/enviar", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun enviarMensagem(@RequestBody request: ChatRequest, principal: Principal): Flux<String> {

        val usuarioLogado = usuarioRepository.findByEmail(principal.name)

            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)

        return chatService.processarChat(
            usuarioId = usuarioLogado.id!!,
            sessaoId = request.sessaoId,
            mensagem = request.mensagem
        ).asFlux()
    }


}