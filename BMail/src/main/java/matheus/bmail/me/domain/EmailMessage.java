package matheus.bmail.me.domain;

/**
 * Representa uma mensagem de email no domínio da aplicação.
 *
 * Esta classe encapsula apenas os dados necessários
 * para envio de uma mensagem, sem conhecimento de
 * protocolos, formatos ou infraestrutura.
 */
public final class EmailMessage {

    /**
     * Endereço do destinatário principal.
     */
    private final String to;

    /**
     * Assunto da mensagem.
     */
    private final String subject;

    /**
     * Corpo da mensagem.
     */
    private final String body;

    /**
     * Indica se o corpo da mensagem está em formato HTML.
     */
    private final boolean html;

    /**
     * Construtor privado para garantir criação
     * apenas via Builder.
     */
    private EmailMessage(Builder builder) {
        this.to = builder.to;
        this.subject = builder.subject;
        this.body = builder.body;
        this.html = builder.html;
    }

    /**
     * Retorna o destinatário da mensagem.
     */
    public String getTo() {
        return to;
    }

    /**
     * Retorna o assunto da mensagem.
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Retorna o corpo da mensagem.
     */
    public String getBody() {
        return body;
    }

    /**
     * Indica se o corpo da mensagem deve ser tratado como HTML.
     */
    public boolean isHtml() {
        return html;
    }

    /**
     * Cria um novo builder para construção da mensagem.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder responsável pela construção controlada
     * de instâncias de EmailMessage.
     */
    public static final class Builder {

        private String to;
        private String subject;
        private String body;
        private boolean html;

        /**
         * Define o destinatário da mensagem.
         *
         * @param to endereço de email do destinatário
         */
        public Builder to(String to) {
            this.to = to;
            return this;
        }

        /**
         * Define o assunto da mensagem.
         *
         * @param subject texto do assunto
         */
        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        /**
         * Define o corpo da mensagem em texto simples.
         *
         * @param body conteúdo textual
         */
        public Builder text(String body) {
            this.body = body;
            this.html = false;
            return this;
        }

        /**
         * Define o corpo da mensagem em formato HTML.
         *
         * @param body conteúdo HTML
         */
        public Builder html(String body) {
            this.body = body;
            this.html = true;
            return this;
        }

        /**
         * Finaliza a construção da mensagem.
         *
         * Garante que todos os campos obrigatórios
         * estejam devidamente definidos.
         */
        public EmailMessage build() {
            if (to == null || subject == null || body == null) {
                throw new IllegalStateException("EmailMessage incompleto");
            }
            return new EmailMessage(this);
        }
    }
}