package matheus.bmail.me.interfaces;

/**
 * Contrato de configuração para envio de emails.
 *
 * Define os parâmetros mínimos necessários para
 * estabelecer uma conexão SMTP e autenticar o remetente.
 *
 * Implementações concretas são responsáveis por fornecer
 * os valores, podendo obtê-los de qualquer fonte.
 */
public interface MailConfig {

    /**
     * Retorna o endereço do servidor SMTP.
     *
     * @return host do servidor SMTP
     */
    String host();

    /**
     * Retorna a porta de comunicação do servidor SMTP.
     *
     * @return porta SMTP
     */
    int port();

    /**
     * Indica se o uso de STARTTLS está habilitado.
     *
     * @return true se STARTTLS estiver ativo
     */
    boolean startTls();

    /**
     * Indica se autenticação SMTP deve ser utilizada.
     *
     * @return true se autenticação estiver habilitada
     */
    boolean authEnabled();

    /**
     * Retorna o endereço de email do remetente.
     *
     * @return email utilizado para autenticação
     */
    String email();

    /**
     * Retorna a credencial associada ao email.
     *
     * @return senha ou token de autenticação
     */
    String password();
}