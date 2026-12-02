package br.edu.ifsp.salto.wif.domain.java;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Verificador de conformidade com a LGPD (Lei nº 13.709/2018) para comunicados acadêmicos.
 * Alerta docentes, coordenadores e equipe CAE antes da publicação caso haja possíveis
 * dados pessoais ou sensíveis no título ou na mensagem.
 */
public final class LgpdComplianceHelper {

    private static final Pattern CPF_PATTERN = Pattern.compile("\\b\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}\\b|\\b\\d{11}\\b");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\(?\\d{2}\\)?\\s?9?\\d{4}-\\d{4}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private static final String[] SENSITIVE_KEYWORDS = {
            "atestado médico", "atestado medico", "cid ", "diagnóstico", "diagnostico",
            "laudo médico", "laudo medico", "doença", "doenca", "cpf", "rg "
    };

    public static final class ValidationResult {
        private final boolean compliant;
        private final List<String> findings;

        public ValidationResult(boolean compliant, List<String> findings) {
            this.compliant = compliant;
            this.findings = java.util.Collections.unmodifiableList(new ArrayList<>(findings));
        }

        public boolean isCompliant() {
            return compliant;
        }

        public List<String> getFindings() {
            return findings;
        }

        public String getSummaryMessage() {
            if (compliant) {
                return "Nenhum indício detectado. Este alerta automático não substitui a revisão do conteúdo.";
            }
            return "Atenção (LGPD): possível presença de " + findings.stream().collect(java.util.stream.Collectors.joining(", "))
                    + ". Evite divulgar dados pessoais ou sensíveis em avisos.";
        }
    }

    private LgpdComplianceHelper() {
    }

    public static ValidationResult inspectNoticeContent(String title, String message) {
        String combined = ((title != null ? title : "") + " " + (message != null ? message : "")).trim();
        String lower = combined.toLowerCase(Locale.ROOT);
        List<String> findings = new ArrayList<>();

        if (CPF_PATTERN.matcher(combined).find()) {
            findings.add("número de CPF");
        }
        if (PHONE_PATTERN.matcher(combined).find()) {
            findings.add("telefone pessoal");
        }
        if (EMAIL_PATTERN.matcher(combined).find()) {
            findings.add("e-mail individual");
        }
        for (String kw : SENSITIVE_KEYWORDS) {
            if (lower.contains(kw)) {
                findings.add("termo sensível (" + kw.trim() + ")");
                break;
            }
        }

        return new ValidationResult(findings.isEmpty(), findings);
    }
}
