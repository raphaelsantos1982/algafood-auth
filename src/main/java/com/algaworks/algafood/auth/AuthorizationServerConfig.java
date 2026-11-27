package com.algaworks.algafood.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;

@Configuration
@EnableAuthorizationServer
public class AuthorizationServerConfig 
	extends AuthorizationServerConfigurerAdapter { // Configurações do servidor de autorização. AuthorizationServerConfigurerAdapter serve como uma classe base para configurar o servidor de autorização OAuth2 no Spring Security. Ele fornece métodos que podem ser substituídos para personalizar o comportamento do servidor de autorização, como configuração de clientes, tokens, endpoints, etc.

	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Override
	public void configure(ClientDetailsServiceConfigurer clients) throws Exception { // Quais clientes estao permitidos a receber um access token e com isso acessar os recursos do Reaource Sevrer(algafood) 
																					 // Quais clientes podem se conectar ao servidor de autorização. O ClientDetailsServiceConfigurer é usado para configurar os detalhes dos clientes OAuth2, como ID do cliente, segredo, tipos de concessão autorizados, escopos, validade do token, etc.
		clients
			.inMemory() // Armazena as informações do cliente na memória. Isso significa que os detalhes do cliente serão mantidos em tempo de execução e não persistidos em um banco de dados. É útil para cenários simples ou de teste, mas não é recomendado para produção, onde um armazenamento persistente (como um banco de dados) seria mais apropriado.
				.withClient("algafood-web") // "clientId" Define o ID do cliente. Este é o identificador exclusivo do cliente OAuth2 que está tentando se autenticar com o servidor de autorização. No caso, o cliente é identificado como "algafood-web".
				.secret(passwordEncoder.encode("web123"))
				.authorizedGrantTypes("password")
				.scopes("write", "read")
				.accessTokenValiditySeconds(60 * 60 * 6); // 6 horas (padrão é 12 horas)
	}
	
	@Override
	public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
		endpoints.authenticationManager(authenticationManager); // Define o gerenciador de autenticação que será usado para autenticar os usuários durante o processo de concessão de token. O AuthenticationManager é responsável por validar as credenciais do usuário e autenticar a solicitação de token.
																// Somente o grant type "password" precisa do AuthenticationManager, pois ele envolve a autenticação do usuário final (usuário que está tentando obter o token). Os outros tipos de concessão, como "client_credentials" ou "authorization_code", não exigem autenticação do usuário final, pois eles lidam com a autenticação do cliente ou do código de autorização.
	}
}