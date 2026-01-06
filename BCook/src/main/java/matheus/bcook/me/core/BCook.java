package matheus.bcook.me.core;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import matheus.bcook.me.model.CookieOptions;

/*
 * BCook - Manipulação segura de cookies em aplicações Java.
 * Esta classe representa o núcleo da biblioteca.
 * 
 * Esta classe fornece métodos para criar, deletar, listar cookies HTTP de forma segura, além de permitir criptografia e descriptografia de strings usando AES/GCM.
 * 
 * A chave AES é fornecida em texto puro e passada via apllication.properties.
 * 
 * O resultado criptografado é convertido para hexadecimal.
 */
public class BCook {

    // Regex para validar nomes válidos de cookies
    private static final Pattern COOKIE_NAME_PATTERN = Pattern.compile("^[!#$%&'*+\\-.^_`|~0-9a-zA-Z]+$");
    private static final Pattern ATTRIBUTE_FORBIDDEN = Pattern.compile("[\\r\\n;]");

    // Constantes para criptografia AES-GCM
    private static final int AES_KEY_LENGTH = 16; // Chave AES de 128 bits.
    private static final int GCM_IV_LENGTH = 12; // Tamanho do vetor de inicialização (IV) em bytes.
    private static final int GCM_TAG_LENGTH_BITS = 128; // Tamanho da tag de autenticação em bits.

    // Chave AES convertida em SecretKeySpec
    private final SecretKeySpec keySpec;

    /**
     * Construtor BCook Inicializa a chave AES a partir de uma string fornecida.
     *
     * @param secretKey chave secreta em texto puro.
     */
    public BCook(String secretKey) {
        // Verifica se a chave secreta não é nula.
        Objects.requireNonNull(secretKey, "secretKey não pode ser nulo");

        // Cria um array de bytes para a chave AES, preenchido até 16 bytes.
        byte[] keyBytes = new byte[AES_KEY_LENGTH];

        // Obtém os bytes da chave fornecida em UTF-8.
        byte[] secretBytes = secretKey.getBytes(StandardCharsets.UTF_8);

        // Copia os bytes da chave fornecida para o array, preenchendo zeros se necessário.
        System.arraycopy(secretBytes, 0, keyBytes, 0, Math.min(secretBytes.length, AES_KEY_LENGTH));

        // Inicializa a chave AES.
        this.keySpec = new SecretKeySpec(keyBytes, "AES");
    }

    // Métodos para manipulação de cookies 
    /**
     * Cria e adiciona um cookie seguro no response HTTP.
     *
     * @param response objeto HttpServletResponse para adicionar o cookie.
     * @param name nome do cookie.
     * @param value valor do cookie.
     * @param options opções adicionais para o cookie (ex: maxAge, path, secure,
     * httpOnly, etc.).
     */
    public void create(HttpServletResponse response, String name, String value, CookieOptions options) {
        // Valida parâmetros obrigatórios.
        Objects.requireNonNull(response, "response não pode ser nulo");
        validateCookieName(name); // Valida o nome do cookie.
        Objects.requireNonNull(options, "CookieOptions não pode ser nulo");

        // Normaliza o path do cookie (default "/").
        String path = normalizePath(options.getPath());

        // Obtém o domínio e valida se não estiver vazio.
        String domain = options.getDomain() == null ? "" : options.getDomain().trim();
        if (!domain.isBlank()) {
            validateAttributeSafe(domain, "domain");
        }

        // Normaliza o atributo SameSite.
        String sameSite = normalizeSameSite(options.getSameSite());

        // Verifica consistência de SameSite=None com Secure=true.
        if ("None".equalsIgnoreCase(sameSite) && !options.isSecure()) {
            throw new IllegalStateException("SameSite=None exige Secure=true");
        }

        // Codifica o valor do cookie para URL.
        String encodedValue = URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);

        // Monta o header do cookie.
        StringJoiner sj = new StringJoiner("; ");
        sj.add(name + "=" + encodedValue); // adiciona nome=valor.
        sj.add("Path=" + path); // adiciona path.

        if (!domain.isBlank()) {
            sj.add("Domain=" + domain); // adiciona domain se presente.

                }if (options.getMaxAge() >= 0) {
            sj.add("Max-Age=" + options.getMaxAge()); // adiciona tempo de vida.

                }if (options.isSecure()) {
            sj.add("Secure"); // adiciona flag Secure.

                }if (options.isHttpOnly()) {
            sj.add("HttpOnly"); // adiciona flag HttpOnly.
        }
        sj.add("SameSite=" + sameSite); // adiciona SameSite.

        // Adiciona o cookie ao response.
        response.addHeader("Set-Cookie", sj.toString());
    }

    /**
     * Deleta um cookie existente definindo Max-Age=0
     *
     * @param response objeto HttpServletResponse.
     * @param name nome do cookie a ser deletado.
     * @param path caminho do cookie.
     * @param domain domínio do cookie.
     */
    public void delete(HttpServletResponse response, String name, String path, String domain) {
        // Valida parâmetros obrigatórios.
        Objects.requireNonNull(response, "response não pode ser nulo");

        // Valida o nome do cookie.
        validateCookieName(name);

        // Normaliza path e domain.
        String p = normalizePath(path);
        // Valida domain se presente.
        String d = domain == null ? "" : domain.trim();

        // Valida domain se não estiver vazio.
        if (!d.isBlank()) {
            validateAttributeSafe(d, "domain");
        }

        // Monta o header para deletar o cookie.
        StringJoiner sj = new StringJoiner("; ");
        sj.add(name + "=; Max-Age=0"); // valor vazio e expiração imediata.
        sj.add("Path=" + p);

        // Adiciona domain se presente.
        if (!d.isBlank()) {
            sj.add("Domain=" + d);
        }

        sj.add("Secure"); // mantém segurança.
        sj.add("HttpOnly"); // mantém HttpOnly.
        sj.add("SameSite=Strict"); // política SameSite estrita para deleção.

        // Adiciona o header ao response.
        response.addHeader("Set-Cookie", sj.toString());
    }

    /**
     * Lista todos os cookies presentes na requisição HTTP.
     *
     * @param request objeto HttpServletRequest.
     * @return mapa imutável de cookies <nome, valor decodificado>.
     */
    public Map<String, String> list(HttpServletRequest request) {
        // Verifica se a requisição é nula.
        if (request == null) {
            return Collections.emptyMap();
        }

        // Obtém os cookies da requisição.
        Cookie[] cookies = request.getCookies();

        // Retorna mapa vazio se não houver cookies.
        if (cookies == null || cookies.length == 0) {
            return Collections.emptyMap();
        }

        // Monta o mapa de cookies decodificados.
        Map<String, String> out = new HashMap<>(cookies.length);

        // Itera sobre os cookies para listagem.
        for (Cookie c : cookies) {
            // Ignora cookies nulos.
            if (c == null) {
                continue;
            }

            // Obtém nome e valor do cookie.
            String name = c.getName();
            // Obtém valor bruto do cookie.
            String rawValue = c.getValue();
            // Decodifica o valor do cookie.
            String decoded;

            // Tenta decodificar o valor.
            try {
                // Decodifica valor de URL.
                decoded = rawValue == null ? "" : URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            } catch (Exception e) {
                // Em caso de erro, mantém valor bruto.
                decoded = rawValue == null ? "" : rawValue;
            }
            // Adiciona ao mapa de saída.
            out.put(name, decoded);
        }
        return Collections.unmodifiableMap(out); // Retorna mapa imutável.
    }

    // ---------- Métodos de criptografia AES-GCM ----------
    /**
     * Criptografa um texto usando AES/GCM/NoPadding
     *
     * @param text texto a ser criptografado.
     * @return string hexadecimal do texto criptografado.
     * @throws Exception em caso de falha na criptografia.
     */
    public String encrypt(String text) throws Exception {
        // Verifica se o texto não é nulo.
        Objects.requireNonNull(text, "text não pode ser nulo");

        // Gera vetor de inicialização (IV) aleatório.
        byte[] iv = new byte[GCM_IV_LENGTH];
        new java.security.SecureRandom().nextBytes(iv);

        // Inicializa cipher AES-GCM.
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        // Configura para modo de criptografia com IV.
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));

        // Executa criptografia.
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));

        // Combina IV + ciphertext para armazenamento.
        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        // Converte para hexadecimal.
        return bytesToHex(combined);
    }

    /**
     * Descriptografa um texto hexadecimal criptografado
     *
     * @param hexCipher texto hexadecimal criptografado.
     * @return texto original.
     * @throws Exception em caso de falha na descriptografia.
     */
    public String decrypt(String hexCipher) throws Exception {
        // Verifica se o texto criptografado não é nulo.
        Objects.requireNonNull(hexCipher, "hexCipher não pode ser nulo");

        // Converte hexadecimal para bytes.
        byte[] all = hexToBytes(hexCipher);

        // Verifica se o tamanho é válido.
        if (all.length < GCM_IV_LENGTH + 1) {
            throw new IllegalArgumentException("ciphertext inválido");
        }

        // Separa IV e ciphertext.
        byte[] iv = new byte[GCM_IV_LENGTH];
        byte[] ct = new byte[all.length - GCM_IV_LENGTH];
        System.arraycopy(all, 0, iv, 0, GCM_IV_LENGTH);
        System.arraycopy(all, GCM_IV_LENGTH, ct, 0, ct.length);

        // Inicializa cipher AES-GCM para descriptografia.
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));

        // Descriptografa.
        byte[] plain = cipher.doFinal(ct);
        return new String(plain, StandardCharsets.UTF_8);
    }

    // Métodos utilitários.
    /**
     * Valida se o nome do cookie é permitido
     */
    private static void validateCookieName(String name) {
        // Verifica se o nome é nulo, vazio ou contém caracteres inválidos
        if (name == null || name.isBlank() || !COOKIE_NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Nome de cookie inválido");
        }
    }

    /**
     * Valida se um atributo do cookie não contém CRLF ou ';'
     */
    private static void validateAttributeSafe(String attr, String which) {
        // Verifica se o atributo é nulo
        if (attr == null) {
            return;
        }

        // Regex para detectar CRLF ou ';'
        if (ATTRIBUTE_FORBIDDEN.matcher(attr).find()) {
            throw new IllegalArgumentException(which + " contém caracteres proibidos (CRLF ou ';')");
        }
    }

    /**
     * Normaliza o path de um cookie (default '/')
     */
    private static String normalizePath(String path) {
        // Define path padrão se nulo ou vazio.
        if (path == null || path.isBlank()) {
            // Define path padrão.
            return "/";
        }
        // Normaliza o path.
        String p = path.trim();

        // Valida o path.
        validateAttributeSafe(p, "path");

        // Garante que o path comece com '/'.
        if (!p.startsWith("/")) {
            // Adiciona '/' no início.
            p = "/" + p;
        }
        
        // Retorna o path normalizado.
        return p;
    }

    /**
     * Normaliza o valor SameSite
     */
    private static String normalizeSameSite(String s) {
        // Define valor padrão se nulo.
        if (s == null) {
            return "Lax";
        }

        // Normaliza o valor.
        String v = s.trim();

        // Valida os valores permitidos.
        if (v.equalsIgnoreCase("Strict")) {
            return "Strict";
        }
        if (v.equalsIgnoreCase("Lax")) {
            return "Lax";
        }
        if (v.equalsIgnoreCase("None")) {
            return "None";
        }

        return "Lax"; // valor padrão
    }

    /**
     * Converte array de bytes para string hexadecimal
     */
    private static String bytesToHex(byte[] bytes) {
        // Converte cada byte para dois dígitos hexadecimais.
        StringBuilder sb = new StringBuilder(bytes.length * 2);

        // Itera sobre os bytes.
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }

        // Retorna a string hexadecimal.
        return sb.toString();
    }

    /**
     * Converte string hexadecimal para array de bytes
     */
    private static byte[] hexToBytes(String hex) {
        // Converte cada par de dígitos hexadecimais para um byte.
        int len = hex.length();

        // Verifica se o comprimento é par.
        byte[] data = new byte[len / 2];

        // Itera sobre os pares de caracteres.
        for (int i = 0; i < len; i += 2) {
            // Converte dois caracteres hexadecimais para um byte.
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}