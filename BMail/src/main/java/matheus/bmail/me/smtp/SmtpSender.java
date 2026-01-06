package matheus.bmail.me.smtp;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;

/**
 * Componente responsável exclusivamente
 * pelo envio de mensagens via SMTP.
 *
 * Não realiza validações de conteúdo nem
 * configurações de sessão.
 */
public final class SmtpSender {

    /**
     * Construtor privado para impedir instanciação.
     */
    private SmtpSender() {}

    /**
     * Envia uma mensagem SMTP já configurada.
     *
     * @param message mensagem pronta para envio
     */
    public static void send(Message message) {
        try {
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro no envio SMTP", e);
        }
    }
}
