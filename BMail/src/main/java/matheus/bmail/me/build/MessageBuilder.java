package matheus.bmail.me.build;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import matheus.bmail.me.domain.EmailMessage;

/**
 * Builder responsável por traduzir um EmailMessage
 * para uma mensagem MIME compatível com SMTP.
 *
 * Atua como camada de adaptação entre domínio e infraestrutura.
 */
public class MessageBuilder {

    /**
     * Mensagem MIME sendo construída.
     */
    private final MimeMessage message;

    /**
     * Inicializa o builder com uma sessão SMTP válida.
     *
     * @param session sessão utilizada para criação da mensagem
     */
    public MessageBuilder(Session session) {
        this.message = new MimeMessage(session);
    }

    /**
     * Define o destinatário principal da mensagem.
     *
     * @param to endereço de email do destinatário
     * @return instância atual do builder
     */
    public MessageBuilder to(String to) throws MessagingException {
        message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(to)
        );
        return this;
    }

    /**
     * Define o assunto da mensagem.
     *
     * @param subject texto do assunto
     * @return instância atual do builder
     */
    public MessageBuilder subject(String subject) throws MessagingException {
        message.setSubject(subject);
        return this;
    }

    /**
     * Aplica o corpo da mensagem de acordo com o tipo
     * definido no objeto de domínio.
     *
     * @param email mensagem de domínio
     * @return instância atual do builder
     */
    public MessageBuilder applyBody(EmailMessage email)
            throws MessagingException {

        if (email.isHtml()) {
            message.setContent(
                    email.getBody(),
                    "text/html; charset=UTF-8"
            );
        } else {
            message.setText(email.getBody());
        }
        return this;
    }

    /**
     * Finaliza e retorna a mensagem construída.
     *
     * @return mensagem pronta para envio
     */
    public Message build() {
        return message;
    }
}
