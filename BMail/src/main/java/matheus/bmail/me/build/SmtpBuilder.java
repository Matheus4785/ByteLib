package matheus.bmail.me.build;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;

/**
 * Builder responsável por criar e configurar
 * uma sessão SMTP.
 *
 * Encapsula propriedades de conexão e autenticação.
 */
public class SmtpBuilder {

    // Endereço do servidor SMTP
    private String host;

    // Porta de comunicação do servidor
    private int port;

    // Indica se STARTTLS está habilitado
    private boolean startTls;

    // Indica se autenticação SMTP é necessária
    private boolean authEnabled;

    // Credenciais do usuário remetente
    private String email;
    private String password;

    /**
     * Define os parâmetros básicos de conexão SMTP.
     *
     * @return instância atual do builder
     */
    public SmtpBuilder config(
            String host,
            int port,
            boolean startTls,
            boolean authEnabled
    ) {
        this.host = host;
        this.port = port;
        this.startTls = startTls;
        this.authEnabled = authEnabled;
        return this;
    }

    /**
     * Define as credenciais utilizadas para autenticação.
     *
     * @param email endereço de email do remetente
     * @param password senha associada ao email
     * @return instância atual do builder
     */
    public SmtpBuilder user(String email, String password) {
        this.email = email;
        this.password = password;
        return this;
    }

    /**
     * Constrói a sessão SMTP a partir das configurações fornecidas.
     *
     * @return sessão SMTP configurada
     */
    public Session builder() {
        Properties props = new Properties();

        props.put("mail.smtp.auth", authEnabled);
        props.put("mail.smtp.starttls.enable", startTls);
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        return Session.getInstance(
                props,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(email, password);
                    }
                }
        );
    }
}
