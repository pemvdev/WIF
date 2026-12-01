package br.edu.ifsp.salto.wif.domain.java;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validador e utilitário de regras institucionais do SUAP (IFSP Campus Salto).
 * Implementado em Java para interoperabilidade direta com a camada Kotlin.
 */
public final class SuapCredentialsValidator {

    private static final Pattern PRONTUARIO_PATTERN = Pattern.compile("^[A-Za-z]{2}\\d{6,8}$");

    private SuapCredentialsValidator() {
    }

    public static String normalizeProntuario(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean isValidProntuario(String raw) {
        String normalized = normalizeProntuario(raw);
        return PRONTUARIO_PATTERN.matcher(normalized).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.trim().length() >= 4;
    }

    public static String buildInstitutionalEmail(String prontuario, boolean isAluno) {
        String normalized = normalizeProntuario(prontuario).toLowerCase(Locale.ROOT);
        if (isAluno) {
            return normalized + "@aluno.ifsp.edu.br";
        }
        return normalized + "@ifsp.edu.br";
    }

    public static double calculateAverageGrade(List<Double> grades) {
        if (grades == null || grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        int count = 0;
        for (Double g : grades) {
            if (g != null) {
                sum += g;
                count++;
            }
        }
        return count == 0 ? 0.0 : sum / count;
    }

    public static int calculateAverageAttendance(List<Integer> attendances) {
        if (attendances == null || attendances.isEmpty()) {
            return 0;
        }
        int sum = 0;
        int count = 0;
        for (Integer a : attendances) {
            if (a != null) {
                sum += a;
                count++;
            }
        }
        return count == 0 ? 0 : Math.round((float) sum / count);
    }

    public static String formatGradePtBr(double grade) {
        return String.format(new Locale.forLanguageTag("pt-BR"), "%.1f", grade);
    }
}
