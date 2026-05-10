package com.example.projeto.juridico.config

import com.example.projeto.juridico.service.UsuarioPersonalizadoService
import io.netty.util.CharsetUtil.encoder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.AuthenticationManagerResolver
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.Customizer // Ajustado aqui
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.web.SecurityFilterChain

//Configuação para criptografia de senha
@Configuration
@EnableWebSecurity
class SenhaConfig(

) {

    @Bean
    fun senhaEnCoder(): BCryptPasswordEncoder = BCryptPasswordEncoder()

    //para comparação das senhas
    @Bean
    fun authenticationProvider(
        userDetailsService: UsuarioPersonalizadoService,
        encoder: BCryptPasswordEncoder
    ): DaoAuthenticationProvider {
        val provider = DaoAuthenticationProvider(userDetailsService) //busca o usuário
        provider.setPasswordEncoder(encoder) //compara com a senha pura com o hash
        return provider
    }

    @Bean
    fun filtrar(http: HttpSecurity, authProvider: DaoAuthenticationProvider): SecurityFilterChain {
        return http
            .cors(Customizer.withDefaults()) // ADICIONE ESTA LINHA
            .csrf { it.disable() }
            .headers { h -> h.frameOptions { frame -> frame.disable() } }
            .authenticationProvider(authProvider)
            .authorizeHttpRequests { auth ->
                // 1º: Abre a porta para o cadastro (Público)
                auth.requestMatchers("/h2-console/**").permitAll()
                auth.requestMatchers("/api/usuarios/cadastro").permitAll()
                auth.requestMatchers("/api/usuarios/login").permitAll()
                // 2º: Tranca a porta para o login (Privado)
                auth.anyRequest().authenticated()
            }
            .httpBasic(Customizer.withDefaults())
            .build()
    }

    // para o login
    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager {
        return config.authenticationManager
    }


}
