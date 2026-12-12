package com.algaworks.algafood.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
		
		// Aqui sao as informações do Resource Owner - Infomações do usuário que vai acessar o Resource Server (algafood). O Resource Owner é o usuário final que possui os recursos protegidos no Resource Server. Ele é responsável por conceder ou negar acesso aos seus recursos, geralmente através de autenticação e autorização. No contexto do OAuth2, o Resource Owner é o usuário que autoriza um cliente a acessar seus recursos em seu nome.
													// Infomfações da aplicação ficam no AuthorizationServerConfig, que é o cliente OAuth2 que vai solicitar o access token ao Authorization Server para acessar os recursos do Resource Server (algafood).
		auth.inMemoryAuthentication()
			.withUser("thiago")
				.password(passwordEncoder().encode("123"))
				.roles("ADMIN")
			.and()
			.withUser("joao")
				.password(passwordEncoder().encode("123"))
				.roles("ADMIN");
	}
	
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.csrf().disable();  //Desativado CSRF
	}
	
	@Bean
	@Override
	protected AuthenticationManager authenticationManager() // Serve para expor o AuthenticationManager como um bean no contexto do Spring, permitindo que ele seja injetado em outras partes da aplicação, como no AuthorizationServerConfig. Isso é necessário porque o AuthorizationServerConfig precisa do AuthenticationManager para autenticar os usuários durante o processo de concessão de token.
			throws Exception {
		return super.authenticationManager();
	}
}