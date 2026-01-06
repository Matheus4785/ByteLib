package matheus.bmail.me.build;

import matheus.bmail.me.interfaces.MailConfig;

/**
 * Implementação concreta e fluente do contrato MailConfig.
 *
 * Atua como Builder e como objeto final de configuração.
 * Permite construção expressiva e encadeada da configuração
 * de email sem expor detalhes de infraestrutura.
 *
 * Esta classe é deliberadamente final para garantir
 * previsibilidade e evitar herança acidental.
 */
public final class MailConfigBuilder implements MailConfig {

    /**
     * Endereço do servidor SMTP.
     */
    private String host;

    /**
     * Porta do servidor SMTP.
     */
    private int port;

    /**
     * Indica se STARTTLS será habilitado.
     */
    private boolean startTls;

    /**
     * Indica se autenticação SMTP será utilizada.
     */
    private boolean authEnabled;

    /**
     * Endereço de email remetente.
     */
    private String email;

    /**
     * Credencial de autenticação SMTP.
     * Normalmente senha de app ou token.
     */
    private String password;

    /**
     * Construtor privado força o uso do método de fábrica,
     * garantindo um ponto único de criação.
     */
    private MailConfigBuilder() {}

    /**
     * Método de fábrica responsável por iniciar
     * a construção da configuração.
     *
     * @return nova instância do builder
     */
    public static MailConfigBuilder newMailConfig() {
        return new MailConfigBuilder();
    }

    /**
     * Define o host do servidor SMTP.
     *
     * @param host endereço do servidor
     * @return o próprio builder
     */
    public MailConfigBuilder host(String host) {
        this.host = host;
        return this;
    }

    /**
     * Define a porta do servidor SMTP.
     *
     * @param port porta de comunicação
     * @return o próprio builder
     */
    public MailConfigBuilder port(int port) {
        this.port = port;
        return this;
    }

    /**
     * Define se o protocolo STARTTLS será habilitado.
     *
     * @param startTls true para habilitar TLS
     * @return o próprio builder
     */
    public MailConfigBuilder startTls(boolean startTls) {
        this.startTls = startTls;
        return this;
    }

    /**
     * Define se autenticação SMTP será utilizada.
     *
     * @param authEnabled true para habilitar autenticação
     * @return o próprio builder
     */
    public MailConfigBuilder auth(boolean authEnabled) {
        this.authEnabled = authEnabled;
        return this;
    }

    /**
     * Define o email remetente.
     *
     * O nome do método é propositalmente "from"
     * para refletir semântica de email.
     *
     * @param email endereço de email
     * @return o próprio builder
     */
    public MailConfigBuilder from(String email) {
        this.email = email;
        return this;
    }

    /**
     * Define a credencial de autenticação.
     *
     * @param password senha ou token SMTP
     * @return o próprio builder
     */
    public MailConfigBuilder password(String password) {
        this.password = password;
        return this;
    }

    /**
     * Finaliza a construção da configuração.
     *
     * Realiza validações mínimas para garantir
     * consistência antes do uso.
     *
     * @return configuração pronta para uso
     */
    public MailConfig build() {
        if (host == null) {
            throw new IllegalStateException("Host SMTP não definido");
        }
        if (email == null) {
            throw new IllegalStateException("Email remetente não definido");
        }
        if (authEnabled && password == null) {
            throw new IllegalStateException("Senha não definida para autenticação");
        }
        return this;
    }

    /**
     * Retorna o host SMTP configurado.
     */
    @Override
    public String host() {
        return host;
    }

    /**
     * Retorna a porta SMTP configurada.
     */
    @Override
    public int port() {
        return port;
    }

    /**
     * Indica se STARTTLS está habilitado.
     */
    @Override
    public boolean startTls() {
        return startTls;
    }

    /**
     * Indica se autenticação SMTP está habilitada.
     */
    @Override
    public boolean authEnabled() {
        return authEnabled;
    }

    /**
     * Retorna o email remetente.
     */
    @Override
    public String email() {
        return email;
    }

    /**
     * Retorna a credencial SMTP.
     */
    @Override
    public String password() {
        return password;
    }
}
