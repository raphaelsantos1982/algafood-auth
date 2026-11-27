# Schema da API — algafood-auth

Contrato dos endpoints expostos pelo servidor de autorização. Porta padrão: `8081`.

## Onde está no Postman

| Item | Valor |
|---|---|
| Workspace | `raphael01@gmail.com's Team's Workspace` (`18ae23ca-487c-465e-833a-fd41e17cbce1`) |
| Collection | `AlgaWorks` (`7ca34d53-8369-45ec-b0a5-4648ebfa5e7d`) |
| Pasta | `algafood-auth` (`bc959a03-acb7-459f-960b-0bf05cb069a8`) |
| Requisição | `algafood-auth` (`c2a365c0-3934-4fb3-82b3-f4b644b8dbfd`) |

A collection `AlgaWorks` também contém a pasta `AlgaFood` (serviço de recursos), que não faz parte deste projeto.

### Estado atual da requisição no Postman

Configurada e alinhada com o código:

- **Método / URL:** `POST http://localhost:8081/oauth/token`
- **Auth:** Basic (`algafood-web` / `web123`)
- **Body:** `x-www-form-urlencoded`
  - `grant_type` = `password`
  - `username` = `thiago`
  - `password` = `123`
- **Headers:** `Accept: application/json` (ativo)

Pontos a observar:

- A requisição usa a variável `thiago`/`123` diretamente, sem environment. Para trocar de usuário, edite o body ou crie um environment.
- As credenciais de cliente e usuário ficam em texto puro na collection. A collection é de workspace compartilhado (`team`). Considere mover para variáveis de environment marcadas como `secret`.
- Não há testes (`tests`) nem scripts (`preRequestScript`) na requisição.
- A collection não tem environment vinculado a este serviço.

## Endpoints

### 1. Obter access token

`POST /oauth/token`

Emite um access token pelo grant type `password`.

**Autenticação do cliente:** HTTP Basic (`Authorization: Basic base64(client_id:client_secret)`).

**Headers**

| Nome | Obrigatório | Valor |
|---|---|---|
| `Authorization` | sim | `Basic YWxnYWZvb2Qtd2ViOndlYjEyMw==` (`algafood-web:web123`) |
| `Content-Type` | sim | `application/x-www-form-urlencoded` |
| `Accept` | recomendado | `application/json` |

**Body (form-urlencoded)**

| Campo | Tipo | Obrigatório | Valor aceito |
|---|---|---|---|
| `grant_type` | string | sim | `password` |
| `username` | string | sim | `thiago` ou `joao` |
| `password` | string | sim | `123` |

**Resposta 200 OK** (observada)

```json
{
  "access_token": "<jwt-or-opaque-token>",
  "token_type": "bearer",
  "expires_in": 21599,
  "scope": "write read"
}
```

| Campo | Tipo | Descrição |
|---|---|---|
| `access_token` | string | Token a ser enviado como `Authorization: Bearer <token>` |
| `token_type` | string | Sempre `bearer` |
| `expires_in` | integer | Segundos até expirar (≈ 6h, valor configurado em 21600 s) |
| `scope` | string | Escopos concedidos, separados por espaço |

Não há `refresh_token` nesta configuração.

**Respostas de erro observadas**

| HTTP | Corpo | Causa |
|---|---|---|
| 400 | `{"error":"invalid_grant","error_description":"Bad credentials"}` | Usuário ou senha incorretos |
| 401 | (corpo vazio) | Client ID ou secret incorretos |

**Exemplo**

```bash
curl -X POST http://localhost:8081/oauth/token \
  -u algafood-web:web123 \
  -H "Accept: application/json" \
  -d "grant_type=password&username=thiago&password=123"
```

### 2. Verificar token (`check_token`)

`POST /oauth/check_token` (padrão do Spring Security OAuth2)

Usado pelo serviço de recursos para validar um token opaco.

**Observado:** sem credenciais, responde `401`. Isso confirma que o endpoint existe e exige autenticação do cliente.

**Não testado** com credenciais: parâmetros esperados são `token` (form) e autenticação Basic do cliente.

### 3. Outros endpoints padrão (não verificados)

O Spring Security OAuth2 registra por padrão `GET /oauth/token_key` (chave de verificação de tokens JWT, se houver) e `/oauth/authorize`. Como o grant `authorization_code` não está habilitado, `/oauth/authorize` não deve ser usado.

## Clientes e usuários

| Tipo | Identificador | Segredo | Grant / papel |
|---|---|---|---|
| Cliente | `algafood-web` | `web123` | `password`; scopes `read`, `write` |
| Usuário | `thiago` | `123` | `ADMIN` |
| Usuário | `joao` | `123` | `ADMIN` |

## Como usar o token no serviço de recursos

```
GET /restaurantes
Authorization: Bearer <access_token>
```

## Observações de manutenção

- Este schema foi levantado a partir do código e validado com uma chamada real ao `/oauth/token`. O `check_token` foi verificado apenas quanto à existência.
- Se os usuários ou o cliente mudarem em `WebSecurityConfig` / `AuthorizationServerConfig`, atualize este arquivo e a requisição no Postman.
