# Amavye: frontend

HTML, CSS e JavaScript puros. Sem build.

## Executar e publicar
- A tela abre com dois cliques em `index.html`, mas login e dados precisam de um servidor: `python3 -m http.server 5500`.
- URL do backend: edite `assets/js/config.js`.
- HostGator: envie o conteúdo desta pasta para `public_html`.

## Antes de funcionar: ajustes no backend
1. **Não há CORS.** Se o site e a API tiverem endereços diferentes (inclusive portas, no teste local), libere a origem exata do site com `allowCredentials(true)` e ative `.cors(...)` no Spring Security.
2. **Cookie `SameSite=Lax`:** site e API precisam estar no mesmo domínio principal (ex.: `amavye.com.br` e `api.amavye.com.br`). No teste local, use `localhost` nos dois.
3. **Em produção:** use HTTPS e mude o cookie para `.secure(true)`.
4. **Não há logout.** O cookie é HttpOnly e vale por 1 hora; "Sair" só esconde a sessão. Crie `POST /api/v1/auth/logout` que apague o cookie.
5. **Acesso negado vira erro 500:** trate `AccessDeniedException` (403) no `GlobalExceptionHandler`.
6. **Revise o CSRF:** com `oauth2ResourceServer`, o Spring costuma dispensar CSRF em requisições que trazem token, inclusive por cookie. Teste um POST sem o cabeçalho.
7. Datas não têm fuso: rode o servidor em `America/Sao_Paulo`.

## Endpoints integrados (prefixo /api/v1)
- `POST /auth/register`, `POST /auth/login`, `GET /auth/csrf`, `GET /users/me`
- `GET, POST /medications`; `GET, PUT, DELETE /medications/{id}`
- `GET, POST /medications/{id}/schedules`; `PUT, DELETE /schedules/{id}`
- `GET /routine/today`
- `POST /intakes`, `GET /intakes/history?date=`, `PUT /intakes/{id}`
- `POST /family/invites`, `POST /family/links/request`, `PUT /family/links/{id}/approve|reject|revoke`
- `POST /information/simplify`

## Pendências
- **Listar vínculos familiares:** não existe endpoint. Por isso o familiar precisa enviar o "código da solicitação" para ser aprovado, e não há lista de estados. Sugestão: `GET /family/links`.
- Existem na API, mas sem tela: `GET /intakes/{id}/audit`, `GET /routine?date=`, `GET /information/source` (a tela usa o link fixo da Anvisa).
- O logotipo em `assets/images/logo.svg` é provisório: troque pelo oficial.
