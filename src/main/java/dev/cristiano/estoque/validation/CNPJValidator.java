package dev.cristiano.estoque.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CNPJValidator implements ConstraintValidator<CNPJ, String> {

    @Override
    public boolean isValid(String cnpj, ConstraintValidatorContext context) {
        if (cnpj == null) {
            return false;
        }

        // Aceita com ou sem formatação: 11.222.333/0001-81 ou 11222333000181
        String clean = cnpj.replaceAll("\\D", "");

        // Deve ter exatamente 14 dígitos
        if (clean.length() != 14) {
            return false;
        }

        // Verifica se todos os dígitos são iguais (CNPJs inválidos como 00.000.000/0000-00)
        if (clean.chars().distinct().count() == 1) {
            return false;
        }

        // Calcula primeiro dígito verificador
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int soma1 = 0;
        for (int i = 0; i < 12; i++) {
            soma1 += Character.getNumericValue(clean.charAt(i)) * pesos1[i];
        }
        int dv1 = 11 - (soma1 % 11);
        if (dv1 >= 10) dv1 = 0;

        // Calcula segundo dígito verificador
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int soma2 = 0;
        for (int i = 0; i < 13; i++) {
            soma2 += Character.getNumericValue(clean.charAt(i)) * pesos2[i];
        }
        int dv2 = 11 - (soma2 % 11);
        if (dv2 >= 10) dv2 = 0;

        // Compara com os dígitos do CNPJ
        return Character.getNumericValue(clean.charAt(12)) == dv1
                && Character.getNumericValue(clean.charAt(13)) == dv2;
    }
}