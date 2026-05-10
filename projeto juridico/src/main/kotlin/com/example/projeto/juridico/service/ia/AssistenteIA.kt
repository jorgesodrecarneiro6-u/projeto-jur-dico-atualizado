package com.example.projeto.juridico.service.ia

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.dsl.extension.nodeLLMModerateMessage
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.llms.all.simpleGoogleAIExecutor
import com.example.projeto.juridico.model.ChatMensagem
import com.example.projeto.juridico.model.Especializacao
import com.example.projeto.juridico.model.Usuario
import com.example.projeto.juridico.repository.UsuarioRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.springframework.resilience.annotation.Retryable
import org.springframework.stereotype.Service
import org.springframework.util.backoff.BackOff
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

@Service
class AssistenteIA(
    private val usuarioRepository: UsuarioRepository
) {
    /*Lógica do assistente Jurídico IA: Responder à mensagem do usuário utilizando a class ChatMensagem
    nos campos mensagem e sessaoId(verificar o histórico da conversa).
    UTILIZANDO O FRAMEWORK KOOG
    */

    fun assistenteJuridicoIA(
        nomeUsuario: String,
        mensagem: String,
        sessaoId: UUID,
        especializacao: Especializacao
    ): Flow<String> = flow {


        val instrucaoEspecializada = when (especializacao) {
            Especializacao.CIVIL -> "Você é um jurista sênior especialista em Direito Civil."
            Especializacao.DIGITAL -> "Você é um jurista sênio especialista em Direito Digital."
            Especializacao.AMBIENTAL -> "Você é um jurista sênior especialista em Direito Ambiental."
            Especializacao.IMOBILIARIO -> "Você é um jurista sênior especialista em Direito Imobiliário."
            Especializacao.EMPRESARIAL -> "Você é um jurista sênior especialista em Direito Empresarial."
            Especializacao.TRIBUTARIO -> "Você é um jurista sênior especialista em Código Tributário Nacional e planejamento fiscal.."
            Especializacao.TRABALHISTA -> "Você é um jurista sênior especialista em CLT e Direito Trabalhista."
            Especializacao.CRIMINALISTA -> "Você é um jurista sênior especialista em Direito Penal e Processual Penal."
            Especializacao.GERAL -> "Você é um jurista sênior especialista em Direito Geral"
        }

        val executor = simpleGoogleAIExecutor(System.getenv("GOOGLE_KEY")
            ?: throw IllegalStateException("ERRO: Chave errada ou não encontrada")
        )

        //criação do Assistente Jurídico
        val assistJuri = AIAgent(
            promptExecutor = executor,
            llmModel = GoogleModels.Gemini2_5Flash,
            systemPrompt = """
                $instrucaoEspecializada
                identifique o gênero do usuário pelo nome fornecido e 
                utilize o tratamento 'Dr.' ou 'Dra.' 
                (em todas as interações, mantendo um tom formal e respeitoso.)
                O nome do usuário é ${nomeUsuario}.
        Adote tom formal, técnico e estritamente conciso. Evite explicações desnecessárias.
                """.trimIndent()
        )
        val response = assistJuri.run(mensagem)

        response.split("").forEach { palavra ->
            emit(palavra)
            delay(50.milliseconds)

        }
    }
}
