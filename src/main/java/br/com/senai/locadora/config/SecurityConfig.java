package br.com.senai.locadora.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/*
 * ============================================================================
 *  [FIXO] SecurityConfig - autenticação HTTP Basic
 * ============================================================================
 *  Este arquivo é praticamente IGUAL em toda prova. Copie inteiro.
 *
 *  O QUE TROCAR NA PROVA (marcado com [MUDA]):
 *    - o usuário e a senha pedidos no enunciado
 *    - a(s) rota(s) pública(s), se o enunciado pedir outra além de /status
 *
 *  O QUE CADA PARTE GARANTE (e vale ponto no critério "Segurança"):
 *    - csrf.disable()  -> sem isso, TODO POST/PUT/PATCH/DELETE dá 403
 *    - STATELESS       -> API REST não guarda sessão (cookie)
 *    - permitAll()     -> rota pública funciona sem login
 *    - authenticated() -> todo o resto exige login
 *    - httpBasic()     -> sem credencial / credencial errada = 401
 *    - BCrypt          -> senha guardada como HASH, nunca em texto puro
 *
 *  COMO TESTAR: Postman -> Authorization -> Basic Auth -> usuário e senha.
 *               requisicoes.http -> "Authorization: Basic usuario senha"
 * ============================================================================
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** REGRAS DE ACESSO: quem pode acessar o quê. */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF serve para sites com formulário + cookie. Em API REST stateless
                // ele só atrapalha: bloquearia todo POST/PUT/PATCH/DELETE com 403.
                .csrf(csrf -> csrf.disable())

                // Sem sessão: cada requisição manda usuário e senha de novo.
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // A ORDEM IMPORTA: a primeira regra que "casar" vale.
                // Regras específicas (permitAll) vêm ANTES do anyRequest().
                .authorizeHttpRequests(auth -> auth
                        // [MUDA] rota(s) pública(s) pedida(s) no enunciado
                        .requestMatchers(HttpMethod.GET, "/status").permitAll()
                        // "/error" é a rota interna de erros do Spring. Liberar evita
                        // que um erro qualquer vire um 401 confuso.
                        .requestMatchers("/error").permitAll()
                        // Todo o resto exige usuário autenticado
                        .anyRequest().authenticated()
                )

                // Liga o HTTP Basic. Sem credenciais ou com credenciais erradas:
                // 401 Unauthorized + cabeçalho "WWW-Authenticate: Basic".
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    /**
     * Codificador de senhas. BCrypt gera um HASH irreversível, com "sal"
     * aleatório. No login, o Spring compara com passwordEncoder.matches(...).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Usuário fixo pedido no enunciado, guardado em memória
     * (cadastro de usuários NÃO costuma ser pedido nessas provas).
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails usuario = User.builder()
                .username("avaliador")                         // [MUDA] usuário do enunciado
                .password(passwordEncoder.encode("senai123"))  // [MUDA] senha do enunciado (sempre com encode!)
                .roles("USER")                                 // obrigatório, mas não usamos perfis
                .build();

        return new InMemoryUserDetailsManager(usuario);
    }
}
