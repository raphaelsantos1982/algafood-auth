# algafood-auth

Servidor de autorização (OAuth2) do ecossistema AlgaFood. Emite access tokens que o serviço de recursos (`algafood`) consome.

> Este serviço **não** expõe dados de negócio. Ele apenas autentica usuários e clientes e emite tokens.

## Stack

| Item | Versão / detalhe |
|---|---|
| Linguagem | Java 17 (`java.version=17`) |
| Build | Maven 3.10.1 via Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Framework base | Spring Boot 2.7.12 (`spring-boot-starter-parent`) |
| Web | `spring-boot-starter-web` (Tomcat 9.0.75 embarcado) |
| Segurança | Spring Security 5.x (via Boot 2.7) |
| OAuth2 | `org.springframework.security.oauth:spring-security-oauth2` **2.3.7.RELEASE** (projeto legado, ver nota abaixo) |
| Hot reload | `spring-boot-devtools` |
| Porta | `8081` (`server.port`) |
| Nome da aplicação | `algafood-auth` |

Dependências de JAXB (`jaxb-api`, `jaxb-core` 2.3.0.1, `jaxb-impl`) estão declaradas para compatibilidade com Java 11+.

## Estrutura

```
src/main/java/com/algaworks/algafood/auth/
├── AuthApplication.java            # @SpringBootApplication, ponto de entrada
├── AuthorizationServerConfig.java  # Configura clientes OAuth2 e endpoints de token
└── WebSecurityConfig.java          # Usuários, PasswordEncoder e AuthenticationManager
src/main/resources/
└── application.properties          # nome da aplicação e porta
```

Não há camadas de domínio, repositórios nem banco de dados. Tudo é configuração em memória.

## Padrões e decisões de implementação

- **Configuração por classe, estilo Spring Security 5.x**: estende `AuthorizationServerConfigurerAdapter` e `WebSecurityConfigurerAdapter` (ambos depreciados nas versões mais novas do Spring Security).
- **Clientes em memória** (`clients.inMemory()`): não persistidos. Adequado para desenvolvimento, não para produção.
- **Usuários em memória** (`inMemoryAuthentication()`): `thiago` e `joao`, ambos com perfil `ADMIN`.
- **Senhas com BCrypt** (`BCryptPasswordEncoder` exposto como bean `PasswordEncoder`).
- **Grant type habilitado: apenas `password`** (Resource Owner Password Credentials). Não há `authorization_code`, `client_credentials` nem `refresh_token`.
- **`AuthenticationManager` exposto como bean** em `WebSecurityConfig` para ser injetado em `AuthorizationServerConfig`.
- **Tempo de vida do access token: 6 horas** (`accessTokenValiditySeconds = 21600`).

## Pré-requisitos

- **JDK 17** instalado e `JAVA_HOME` apontando para ele.
  Verificado neste ambiente: `openjdk 17.0.18` (Temurin).
- **Não é preciso instalar Maven**: o projeto usa o Maven Wrapper, que baixa Maven 3.10.1 automaticamente na primeira execução.
- Acesso à internet na primeira execução (download de dependências para `~/.m2/repository`).
- Porta **8081** livre.

## Como subir localmente

Na raiz do projeto:

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Alternativas:

```bash
# Gerar o JAR e executar
./mvnw clean package -DskipTests
java -jar target/algafood-auth-0.0.1-SNAPSHOT.jar

# Só compilar
./mvnw -DskipTests compile

# Rodar testes
./mvnw test
```

Ou execute `AuthApplication` pela IDE (STS/Eclipse ou IntelliJ).

### Verificar que subiu

```bash
curl -i -X POST http://localhost:8081/oauth/token \
  -u algafood-web:web123 \
  -H "Accept: application/json" \
  -d "grant_type=password&username=thiago&password=123"
```

Resposta esperada: `HTTP 200` com `access_token`, `token_type`, `expires_in` e `scope`.

Detalhes do endpoint estão em [`docs/postman-schema.md`](docs/postman-schema.md).

### Erros comuns

| Sintoma | Causa provável |
|---|---|
| `Port 8081 was already in use` | Outra instância (IDE, outro terminal) já está rodando. Encerre-a. |
| `invalid_grant` / `Bad credentials` | Usuário ou senha incorretos. |
| `401 Unauthorized` | Client ID ou secret incorretos (`algafood-web` / `web123`). |
| `Class-Path manifest attribute ... do not exist` nos logs | Aviso do devtools sobre JARs de JAXB; não impede a execução. |

## Credenciais de desenvolvimento

Definidas no código, **não** devem ser usadas em produção:

| Tipo | Identificador | Segredo | Observação |
|---|---|---|---|
| Cliente OAuth2 | `algafood-web` | `web123` | Grant `password`, scopes `read` e `write` |
| Usuário | `thiago` | `123` | Papel `ADMIN` |
| Usuário | `joao` | `123` | Papel `ADMIN` |

## Notas e pontos de atenção

1. **Stack OAuth2 legada (escolha didática).** O projeto usa `spring-security-oauth2`, que está em fim de vida. Ele é apresentado de propósito, porque ainda há muitos projetos legados em produção com essa stack. A migração para o Spring Authorization Server está prevista para as próximas aulas do curso.
2. **Segredos e senhas no código (ajuste planejado).** O client secret e as senhas dos usuários estão hardcoded em `AuthorizationServerConfig` e `WebSecurityConfig`. Isso é aceitável só para estudo local. A abordagem recomendada, em ordem:
   - **Externalizar:** remover os literais do Java e ler de propriedades com placeholders, por exemplo `algafood.auth.client.secret=${ALGAFOOD_AUTH_CLIENT_SECRET}`. Agrupar essas propriedades em uma classe `@ConfigurationProperties`, para validar a configuração na subida da aplicação.
   - **Sem valores padrão no repositório:** não colocar segredos reais no `application.properties` versionado. Se a variável não existir, a aplicação deve falhar ao iniciar, em vez de subir com um segredo conhecido.
   - **Guardar só hashes:** usar `PasswordEncoderFactories.createDelegatingPasswordEncoder()` (senhas no formato `{bcrypt}...`), tanto para o cliente quanto para os usuários. Assim o código nunca carrega senha em texto puro.
   - **Usuários fora do código:** trocar `inMemoryAuthentication()` por um `UserDetailsService` apoiado em banco (JPA), que é o caminho natural para o AlgaFood.
   - **Clientes e Postman:** trocar o secret `web123` e as senhas `123` em qualquer ambiente compartilhado. Na collection do Postman, usar variáveis de environment marcadas como `secret`, e não valores fixos.
3. **Sem `refresh_token`.** O token emitido não inclui refresh token (observado na resposta real).
4. **Versão de documentação divergente.** `HELP.md` gerado pelo Initializr aponta para docs do Spring Boot 4.2.0, mas o projeto usa 2.7.12. Use as docs da 2.7.x.
5. **Alterações não commitadas.** No momento, `AuthorizationServerConfig.java` e `WebSecurityConfig.java` têm modificações em relação ao último commit (`55a68df`). Este README descreve o estado do working tree.
6. **Hot reload.** `spring-boot-devtools` reinicia a aplicação a cada alteração em classes no classpath.

## Referências

- Schema da API e collection no Postman: [`docs/postman-schema.md`](docs/postman-schema.md)
