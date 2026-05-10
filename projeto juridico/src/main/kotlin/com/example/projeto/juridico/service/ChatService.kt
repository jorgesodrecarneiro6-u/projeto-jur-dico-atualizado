package com.example.projeto.juridico.service

import com.example.projeto.juridico.model.ChatMensagem
import com.example.projeto.juridico.model.Especializacao
import com.example.projeto.juridico.model.Role
import com.example.projeto.juridico.repository.ChatMensagemRepository
import com.example.projeto.juridico.repository.UsuarioRepository
import com.example.projeto.juridico.service.ia.AssistenteIA
import jakarta.persistence.EntityNotFoundException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ChatService(
    private val chatMensagemRepository: ChatMensagemRepository,

    private val usuarioRepository: UsuarioRepository,
    //injeção do agenteIA
    private val assistenteIa: AssistenteIA
) {
    @Transactional
    fun processarChat(usuarioId: UUID, mensagem: String, sessaoId: UUID?): Flow<String> {

        //Busca o nome do usuário
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { EntityNotFoundException("Usuário não encontrado") }

        //Validação de Segurança: Impede que um usuário acesse o chat de outro
        if (sessaoId != null && !chatMensagemRepository.existsBySessaoIdAndUsuarioId(sessaoId, usuarioId)) {
            throw SecurityException("Acesso negado: Esta sessão não pertence a este usuário.")
        }
        val nome = usuario.nome
        val sessaoFinal = sessaoId ?: UUID.randomUUID()

        //Salva a mensagem do usuário ao assistente IA.
        val novaMensagem = ChatMensagem(
            usuario = usuario,
            mensagem = mensagem,
            sessaoId = sessaoFinal,
            remetente = Role.USER
        )
        chatMensagemRepository.save(novaMensagem)


        //Busca as 10 últimas sessões do usuário. Para que o assistente IA seja mais preciso.
        val historico = chatMensagemRepository.findBySessaoId(
            sessaoId = sessaoFinal, PageRequest.of(
                0, 10,
                Sort.by("enviadoEm").descending()
            )
        ).reversed()

        return flow {
            val resposta = StringBuilder()

            assistenteIa.assistenteJuridicoIA(
                usuario.nome, mensagem, sessaoFinal, usuario.especializacao
            ).collect { pedaco ->
                resposta.append(pedaco)
                emit(pedaco)
                /*resposta.append(pedaco)
                emit(resposta.toString())
                 */
            }
            chatMensagemRepository.save(
                ChatMensagem(
                    usuario = usuario,
                    mensagem = mensagem,
                    sessaoId = sessaoFinal,
                    remetente = Role.ASSISTANT
                )
            )

        }


    }

}