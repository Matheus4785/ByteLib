package matheus.bmail.me;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import matheus.bmail.me.build.MessageBuilder;
import matheus.bmail.me.build.SmtpBuilder;
import matheus.bmail.me.domain.EmailMessage;
import matheus.bmail.me.interfaces.MailConfig;
import matheus.bmail.me.smtp.SmtpSender;

/**
 * Fachada principal da biblioteca BMail.
 * Centraliza a configuração da sessão SMTP e expõe
 * uma API simples para envio de emails.
 *
 * Esta classe controla o ciclo de vida da infraestrutura
 * necessária para envio de mensagens.
 */
public final class BMailCon {

    /**
     * Sessão SMTP imutável, criada a partir da configuração fornecida.
     * Mantida enquanto a instância de BMail estiver ativa.
     */
    private final Session session;

    /**
     * Cria uma instância do BMail a partir de uma configuração abstrata.
     *
     * A configuração é convertida internamente em uma Session SMTP,
     * isolando detalhes de infraestrutura do código cliente.
     *
     * @param config configuração de email fornecida pelo usuário
     */
    public BMailCon(MailConfig config) {
        this.session = new SmtpBuilder()
                .config(
                        config.host(),
                        config.port(),
                        config.startTls(),
                        config.authEnabled()
                )
                .user(
                        config.email(),
                        config.password()
                )
                .builder();
    }

    /**
     * Envia um email baseado em um objeto de domínio.
     *
     * Converte o EmailMessage em uma mensagem MIME e
     * delega o envio ao componente responsável por SMTP.
     *
     * @param email mensagem de domínio a ser enviada
     */
    public void send(EmailMessage email) {
        try {
            Message message = new MessageBuilder(session)
                    .to(email.getTo())
                    .subject(email.getSubject())
                    .applyBody(email)
                    .build();

            SmtpSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar email", e);
        }
    }

    public static String readHtml(String path) {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao ler arquivo HTML: " + path,
                    e
            );
        }
    }
}
