# Byte Lib

## Visão Geral

A **ByteLib** é uma coleção de bibliotecas Java projetadas para simplificar tarefas de desenvolvimento comuns, mantendo o controle explícito e evitando dependências excessivas. Cada biblioteca resolve um problema específico com uma abordagem direta e previsível, permitindo que desenvolvedores mantenham responsabilidade completa sobre o fluxo de execução e configuração.

## Propósito

A proposta é reduzir retrabalho, manter controle explícito do código e respeitar práticas tradicionais da programação Java.

Os principais objetivos são:

- **Controle sobre Conveniência**: Lógica de funcionamento explícita;
- **Transparência Total**: Comportamento previsível e fácil depuração;
- **Independência Modular**: Use apenas o que necessita, sem dependências forçadas;
- **Responsabilidade Explícita**: Você decide como e quando usar cada recurso.

## Estrutura da ByteLib

A ByteLib é dividida por módulos. Cada módulo resolve um problema específico e não obriga dependências desnecessárias aos demais.

O desenvolvedor escolhe apenas os componentes que precisa utilizar de acordo com o projeto e a demanda.

## Observações Técnicas — ByteLib (Geral)

- A **ByteLib** não é framework e não tenta assumir controle do ciclo de vida da aplicação;
- Não há injeção de dependência, reflexão ou geração automática de código;
- O desenvolvedor mantém responsabilidade explícita sobre:
  - Fluxo de execução;
  - Tratamento de erros;
  - Configuração de infraestrutura.
- As bibliotecas foram projetadas para uso direto, leitura simples e fácil depuração;
- O uso pode ser parcial: cada módulo é independente.

## Instalação

### Maven

Baixe e instale a biblioteca que irá usar e execute o comando
```bash
mvn clean install
```
dentro da pasta da biblioteca.
ex:
```bash
C:\ByteLib\BDL> mvn clean install
```

EAdicione as dependências necessárias ao seu `pom.xml`:

```xml
<!-- BDL - Camada de Banco de Dados -->
<dependency>
    <groupId>matheus.bdl.me</groupId>
    <artifactId>bdl</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- BMail - Envio de Emails -->
<dependency>
    <groupId>matheus.bmail.me</groupId>
    <artifactId>bmail</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- BCook - Manipulação Segura de Cookies -->
<dependency>
    <groupId>matheus.bcook.me</groupId>
    <artifactId>bcook</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
dependencies {
    implementation 'matheus.bdl.me:bdl:1.0.0'
    implementation 'matheus.bmail.me:bmail:1.0.0'
    implementation 'matheus.bcook.me:bcook:1.0.0'
}
```

### Requisitos de Sistema

- **Java**: Versão 8 ou superior;
- **Spring Boot (apenas para BCook)**: 3.2.1+;
- **Jakarta ServletAPI**: 5.0+ (para aplicações web ou Spring Boot).

# Bibliotecas

Segue abaixo todas as bibliotecas da **ByteLib**.

## BDL (Byte Database Layer)

O **BDL** é o módulo responsável por fornecer uma camada de abstração sobre JDBC para acesso a bancos de dados relacionais, mantendo o controle explícito sobre conexões e queries SQL.

### Características

- **Controle Total**: Conexões gerenciadas manualmente;
- **SQL Direto**: Escreva suas próprias queries sem abstrações mágicas;
- **Suporte Multi-Banco**: MySQL e PostgreSQL;
- **Mapeamento Manual**: Controle total sobre como os dados são transformados em objetos.

### Estrutura  de componentes do BDL

```java
// Interfaces Principais
Config                // Contrato para configuração do banco
DriverData            // Contrato para drivers de conexão
ConnectionProvider    // Provedor de conexões JDBC
QueryExecutor         // Executor de queries SQL
RowMapper<T>          // Mapeador de linhas ResultSet para objetos

// Implementações Concretas
MySQLConfig           // Configuração para MySQL
PostgreSQLConfig      // Configuração para PostgreSQL
BDLCon                // Classe principal de operações
```

Atualmente, o **BDL** oferece suporte somente a **MySQL** e **PostgreSQL**.

### Exemplo de uso do BDL

### Configuração do Banco de Dados

```java
import matheus.bdl.me.BDLCon;
import matheus.bdl.me.config.MySQLConfig;
import matheus.bdl.me.config.PostgreSQLConfig;
import matheus.bdl.me.interfaces.Config;

// Para MySQL
Config configMySQL = new MySQLConfig(
    "localhost",      // Host do servidor
    3306,             // Porta (padrão MySQL)
    "meu_banco",      // Nome do banco de dados
    "usuario",        // Usuário de acesso
    "senha_segura"    // Senha
);

// Para PostgreSQL
Config configPostgres = new PostgreSQLConfig(
    "localhost",      // Host do servidor
    5432,             // Porta (padrão PostgreSQL)
    "meu_banco",      // Nome do banco de dados
    "postgres",       // Usuário de acesso
    "senha_segura"    // Senha
);
```

### Execução de Queries

```java
import java.sql.SQLException;
import java.util.List;

// Criar instância do gerenciador
BDLCon banco = new BDLCon(configMySQL);

try {
    // Estabelecer conexão explicitamente
    banco.connect();
    
    // Executar query SELECT com mapeamento personalizado
    List<Usuario> usuarios = banco.query(
        "SELECT id, nome, email FROM usuarios WHERE ativo = ?",
        rs -> new Usuario(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("email")
        ),
        true  // Parâmetro para a query (ativo = true)
    );
    
    // Processar resultados
    for (Usuario usuario : usuarios) {
        System.out.println(usuario);
    }
    
    // Executar UPDATE (valida se SQL começa com "update")
    int linhasAfetadas = banco.update(
        "UPDATE usuarios SET ultimo_acesso = NOW() WHERE id = ?",
        12345L
    );
    
    System.out.println("Linhas atualizadas: " + linhasAfetadas);
    
} catch (SQLException e) {
    System.err.println("Erro de banco de dados: " + e.getMessage());
} finally {
    // Fechar conexão explicitamente
    try {
        banco.disconnect();
    } catch (SQLException e) {
        System.err.println("Erro ao desconectar: " + e.getMessage());
    }
}
```
### Observações Técnicas — BDL (Byte Database Layer)

#### Responsabilidades do Desenvolvedor

- **SQL Manual**: Escrever e manter todas as queries;
- **Gerenciamento de Conexão**: Abrir e fechar conexões explicitamente;
- **Mapeamento de Dados**: Converter `ResultSet` para objetos manualmente;
- **Tratamento de Erros**: Capturar e tratar exceções SQL;
- **Gerenciamento de Transações**: Implementar transações manualmente quando necessário.

### Limitações

- **Suporte Limitado**: Apenas MySQL e PostgreSQL;
- **Sem Pool de Conexões**: Cada instância gerencia uma única conexão;
- **Validação de UPDATE**: O método `update()` verifica se o SQL começa com "update";
- **Transações**: Não há suporte embutido para transações.

#### Decisões Técnicas

- **Sem ORM**: Evita complexidade e comportamentos imprevisíveis;
- **SQL Explícito**: Melhor performance e controle de otimização;
- **Interface Clara**: Separação entre configuração, conexão e execução;
- **Tipagem Forte**: Erros detectados em tempo de compilação quando possível.

---

## BMail (Byte Mail)

O BMail é uma biblioteca para envio de e-mails via SMTP com API fluente e configuração explícita, baseada em Jakarta Mail.

### Características

- **API Fluente**: Builders para configuração e construção de mensagens;
- **Configuração Explícita**: Controle total sobre parâmetros SMTP;
- **Suporte a HTML**: Envio de emails com conteúdo HTML ou texto simples;
- **Sessão Imutável**: Configuração SMTP definida uma vez durante inicialização.

### Estrutura de componentes do BMail

```java
// Interfaces Principais
MailConfig            // Contrato para configuração SMTP

// Classes Principais
BMailCon              // Classe principal de envio
MailConfigBuilder     // Builder para configuração SMTP
EmailMessage          // Representação de mensagem de email
MessageBuilder        // Builder para mensagens MIME
SmtpSender           // Componente de envio SMTP
```



### Exemplo de uso do BMail

#### Leitura de Templates HTML

```java
// Método utilitário para ler templates de arquivo
String conteudoHtml = BMailCon.readHtml("caminho/para/template.html");

// Substituição simples de placeholders
conteudoHtml = conteudoHtml.replace("{{nome}}", "Nome da Pessoa")
                          .replace("{{link}}", "https://exemplo.com");
```



#### Configuração do Servidor SMTP

```java
import matheus.bmail.me.BMailCon;
import matheus.bmail.me.build.MailConfigBuilder;
import matheus.bmail.me.interfaces.MailConfig;

// Configuração usando builder fluente
MailConfig config = MailConfigBuilder.newMailConfig()
    .host("smtp.gmail.com")           // Servidor SMTP
    .port(587)                        // Porta (587 para TLS)
    .startTls(true)                   // Habilitar STARTTLS
    .auth(true)                       // Habilitar autenticação
    .from("email@gmail.com")          // Email remetente
    .password("senha_app")            // Senha ou senha de app
    .build();                         // Construir configuração final

// Criar instância do BMail com a configuração
BMailCon bmail = new BMailCon(config);
```

#### Construção e Envio de Emails

```java
import matheus.bmail.me.domain.EmailMessage;

// Email em texto simples
EmailMessage textoSimples = EmailMessage.builder()
    .to("destinatario@exemplo.com")
    .subject("Assunto do Email")
    .text("Conteúdo em texto simples do email.")
    .build();

// Email em HTML (com template externo)
EmailMessage htmlEmail = EmailMessage.builder()
    .to("destinatario@exemplo.com")
    .subject("Email com HTML")
    .html(BMailCon.readHtml("templates/email.html"))  // Carrega HTML de arquivo
    .build();

// Email em HTML (com string direta)
EmailMessage htmlDireto = EmailMessage.builder()
    .to("destinatario@exemplo.com")
    .subject("Bem-vindo")
    .html("<h1>Olá!</h1><p>Bem-vindo ao nosso sistema.</p>")
    .build();
```

#### Envio e Tratamento de Erros

```java
try {
    // Enviar email (síncrono)
    bmail.send(textoSimples);
    System.out.println("Email enviado com sucesso!");
    
} catch (RuntimeException e) {
    // BMail encapsula exceções em RuntimeException
    System.err.println("Falha no envio: " + e.getMessage());
    e.printStackTrace();
}
```

#### Configurações SMTP Comuns

```java
// Gmail
MailConfigBuilder.newMailConfig()
    .host("smtp.gmail.com")
    .port(587)
    .startTls(true)
    .auth(true)
    .from("seuemail@gmail.com")
    .password("senha_de_app")  // Use senha de aplicativo, não senha normal
    .build();

// Outlook/Office365
MailConfigBuilder.newMailConfig()
    .host("smtp.office365.com")
    .port(587)
    .startTls(true)
    .auth(true)
    .from("seuemail@outlook.com")
    .password("sua_senha")
    .build();
```



### Observações Técnicas — BMail (Byte Mail)

#### Responsabilidades do Desenvolvedor

- **Configuração SMTP**: Fornecer parâmetros corretos do servidor;
- **Credenciais Seguras**: Gerenciar senhas/tokens de forma segura;
- **Conteúdo HTML**: Garantir HTML válido e compatível;
- **Tratamento de Erros**: Capturar exceções de envio.

#### Limitações

- **Envio Síncrono**: Não há suporte a envio assíncrono embutido;
- **Sem Anexos**: Não suporta anexos de arquivos;
- **Destinatários Únicos**: Apenas um destinatário por e-mail (TO);
- **Sem Retry**: Não tenta reenvio automático em caso de falha.

## BCook (Byte Cookie)

O BCook é uma biblioteca para manipulação segura de cookies HTTP em aplicações Java, com suporte a criptografia AES-GCM e configuração explícita de atributos de segurança.

### Características

- **Segurança por Padrão**: HttpOnly, Secure e SameSite configuráveis;
- **Criptografia AES-GCM**: Valores sensíveis protegidos com criptografia forte;
- **Validação Rigorosa**: Prevenção contra cookies malformados;
- **Spring Boot Ready**: Auto-configuração para aplicações Spring;
- **Controle Total**: Cada atributo de cookie configurado explicitamente.

### Estrutura de componentes do BCook

```java
// Classes Principais
BCook                      // Núcleo da biblioteca
CookieOptions             // Configuração de atributos de cookies
BCookAutoConfiguration    // Auto-configuração Spring Boot (opcional)

// Spring Boot - Integração
@Configuration
public class BCookAutoConfiguration {
    @Bean
    public BCook bcook(@Value("${bcook.secret.key}") String secretKey) {
        return new BCook(secretKey);
    }
}
```

### Exemplo de  Uso

#### Inicialização

Uso direto (Sem Spring)

```java
import matheus.bcook.me.core.BCook;
import matheus.bcook.me.model.CookieOptions;

// Chave secreta para criptografia (mínimo 16 caracteres)
String secretKey = "minha-chave-secreta-16-chars";

// Criar instância do BCook
BCook bCook = new BCook(secretKey);
```

Uso com Spring Boot

```yaml
# application.yml
bcook:
  secret.key: "sua-chave-secreta-aqui"  # Deve ter pelo menos 16 caracteres
```

```java
import matheus.bcook.me.core.BCook;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class MeuServico {
    
    @Autowired
    private BCook bCook;  // Injetado automaticamente
    
    public void metodoComCookie() {
        // Usar bCook normalmente
    }
}
```

#### Criação de Cookies Seguros

```java
import jakarta.servlet.http.HttpServletResponse;

// Configurar opções do cookie
CookieOptions options = new CookieOptions();
options.setPath("/");                 // Caminho do cookie
options.setMaxAge(3600);              // Expira em 1 hora (segundos)
options.setSecure(true);              // Apenas HTTPS (obrigatório em produção)
options.setHttpOnly(true);            // Não acessível via JavaScript
options.setSameSite("Strict");       // Proteção contra CSRF

// Criar valor seguro (com criptografia opcional)
String valorSensivel = "dado-confidencial-123";
String valorCriptografado = bCook.encrypt(valorSensivel);  // Opcional

// Criar cookie no response
bCook.create(response, "meu_cookie", valorCriptografado, options);
```

#### Leitura de Cookies da Requisição

```java
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

// Ler todos os cookies da requisição
Map<String, String> cookies = bCook.list(request);

// Obter e descriptografar valor específico
String valorCriptografado = cookies.get("meu_cookie");
if (valorCriptografado != null && !valorCriptografado.isEmpty()) {
    try {
        String valorOriginal = bCook.decrypt(valorCriptografado);
        System.out.println("Valor descriptografado: " + valorOriginal);
    } catch (Exception e) {
        System.err.println("Falha na descriptografia: " + e.getMessage());
        // Tratar como cookie inválido
    }
}
```

#### Remoção de Cookies

```java
// Remover cookie definindo Max-Age=0
bCook.delete(response, "meu_cookie", "/", "meudominio.com");

// Remover sem especificar domínio (usa domínio atual)
bCook.delete(response, "meu_cookie", "/", null);
```

#### Criptografia e Descriptografia

```java
// Criptografar dados sensíveis
String textoOriginal = "dado-sensivel-123";
String textoCriptografado = bCook.encrypt(textoOriginal);
System.out.println("Criptografado: " + textoCriptografado);  // Hexadecimal

// Descriptografar
String textoRecuperado = bCook.decrypt(textoCriptografado);
System.out.println("Original: " + textoRecuperado);
```

### Observações Técnicas — BCook

#### Responsabilidades do Desenvolvedor

- **Gerenciamento de Chaves**: Armazenar chave AES de forma segura;
- **Configuração de Segurança**: Definir atributos corretos (Secure, HttpOnly, SameSite);
- **Rotação de Chaves**: Implementar rotação periódica em produção;
- **Tratamento de Falhas**: Lidar com cookies corrompidos ou inválidos.

#### Regras de Segurança

- **SameSite=None**: Exige `Secure=true` obrigatoriamente;
- **Chave AES**: Mínimo 16 caracteres para 128-bit encryption;
- **HttpOnly**: Sempre habilitado para cookies de sessão;
- **Validação de Nomes**: Apenas caracteres permitidos pelo RFC 6265.

#### Limitações

- **Tamanho da Chave**: A chave é truncada/preenchida para 16 bytes;
- **Tamanho do Cookie**: Valores criptografados podem exceder limites de tamanho;
- **Spring Boot 3+**: Requer Jakarta Servlet API (não Javax).

#### Configurações Recomendadas para Produção

```java
// Cookie de Sessão Seguro
CookieOptions sessaoOptions = new CookieOptions();
sessaoOptions.setPath("/");
sessaoOptions.setMaxAge(86400);  // 24 horas
sessaoOptions.setSecure(true);   // Apenas HTTPS
sessaoOptions.setHttpOnly(true); // Inacessível via JS
sessaoOptions.setSameSite("Strict");

// Cookie de Autenticação
CookieOptions authOptions = new CookieOptions();
authOptions.setPath("/api");
authOptions.setMaxAge(3600);     // 1 hora
authOptions.setSecure(true);
authOptions.setHttpOnly(true);
authOptions.setSameSite("Lax");  // Mais flexível para APIs
```

# Considerações de Segurança

## BCook - Chaves de Criptografia

### **AVISO IMPORTANTE**

1. **NUNCA** commitar chaves AES em repositórios de código;
2. Use variáveis de ambiente ou serviços de gerenciamento de segredos;
3. Implemente rotação periódica de chaves em ambientes de produção;
4. A chave deve ter pelo menos 16 caracteres (128 bits).

```java
# Exemplo de configuração segura
String BCOOK_SECRET_KEY="sua-chave-super-secreta-aqui"
```

## BMail - Credenciais SMTP

- Use **senhas de aplicativo** ao invés de senhas normais para serviços como Gmail;
- Considere usar serviços de e-mail transacionais para volumes altos;
- Nunca exponha credenciais em logs ou mensagens de erro.

## BDL - Conexões de Banco

- Use conexões SSL/TLS para bancos de dados em produção;
- Implemente pool de conexões externo se necessário;
- Valide e sanitize todas as entradas de usuário antes de usar em queries.

# Solução de Problemas Comuns

## BCook

**Erro**: `"Propriedade bcook.secret.key deve ser definida"`

**Solução**: Adicione a propriedade no `application.properties`:

```properties
bcook.secret.key=sua-chave-aqui
```

**Erro**: `"SameSite=None exige Secure=true"`
**Solução**: Configure `options.setSecure(true)` quando usar SameSite=None;

## BDL

**Erro**: `"Connection is not open"`
**Solução**: Chame `banco.connect()` antes de executar queries

**Erro**: `"A SQL informada não começa com 'update'"`
**Solução**: O método `update()` valida se o SQL começa com UPDATE

## BMail

**Erro**: `"Authentication failed"`
**Solução**:

1. Verifique usuário e senha
2. Para Gmail, use "senha de aplicativo"
3. Verifique se o acesso a apps menos seguros está habilitado

# Contribuindo para a ByteLib

```yaml
{BIB}/src/main/java/matheus/
  /bcook/me/          # Biblioteca BCook
    /config/          # Configurações Spring Boot
    /core/            # Núcleo da biblioteca
    /model/           # Modelos de dados
  
  /bdl/me/            # Biblioteca BDL
    /config/          # Configurações de banco
    /core/            # Interfaces centrais
    /example/         # Exemplos de uso
    /infra/           # Implementações de infraestrutura
    /interfaces/      # Contratos e interfaces
  
  /bmail/me/          # Biblioteca BMail
    /build/           # Builders e fábricas
    /domain/          # Objetos de domínio
    /interfaces/      # Contratos
    /smtp/            # Componentes SMTP
```



## Diretrizes para Contribuição

- **Mantenha a Filosofia**: Controle explícito sobre conveniência automática;
- **Testes Unitários**: Adicione testes para novas funcionalidades;
- **Documentação**: Atualize README e exemplos de código;
- **Compatibilidade**: Mantenha compatibilidade com Java 8+;
- **Código Limpo**: Siga os padrões existentes na base de código;

## Reportando Problemas

- Verifique se o problema não é já documentado;
- Forneça exemplo mínimo reproduzível;
- Inclua versão da biblioteca e ambiente de execução;

# Informações de Licença e Autoria

**Desenvolvedor**: Matheus Santiago Araújo
**E-mail**: matheusaraujo4785@gmail.com
**Organização**: Matheus S.A - DEV
**Repositório**: https://github.com/Matheus4785/ByteLib

## Licença

As bibliotecas ByteLib estão disponíveis para uso conforme os termos definidos no repositório oficial. Consulte o arquivo LICENSE no repositório para detalhes completos.

# Considerações Finais

A ByteLib foi projetada para desenvolvedores que valorizam:

1. **Controle Explicito**: Sem comportamentos mágicos ou automáticos
2. **Transparência**: Código fácil de ler, depurar e entender
3. **Manutenibilidade**: Estrutura clara que facilita manutenção de longo prazo
4. **Performance Previsível**: Sem overhead desnecessário de frameworks complexos

Estas bibliotecas são ideais para:

- Projetos que exigem controle fino sobre comportamento
- Sistemas onde performance previsível é crítica
- Equipes que preferem código explícito sobre convenções implícitas
- Ambientes onde simplicidade e confiabilidade são prioridades

Não recomendadas para:

- Projetos que buscam desenvolvimento rápido a qualquer custo
- Times que preferem convenção sobre configuração
- Aplicações que dependem fortemente de injeção de dependência automática

Lembre-se: **Você está no controle**. Cada decisão de como e quando usar estas bibliotecas é sua, e cada consequência é explícita e previsível.