// A sessão fica no cookie HttpOnly AMAVYE_AUTH; o JavaScript nunca lê o token.
const usuarioAtual = () => api("/users/me");
const entrar = dados => api("/auth/login", { method: "POST", body: dados });
const cadastrar = dados => api("/auth/register", { method: "POST", body: dados });
