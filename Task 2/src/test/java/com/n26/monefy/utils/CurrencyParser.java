package com.n26.monefy.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utility for parsing currency strings displayed by Monefy into doubles.
 *
 * Monefy formats balances as e.g. "$1,250.00", "1 250,00 €", "-50.00".
 * This parser strips currency symbols, handles locale-specific separators,
 * and returns a plain double suitable for assertion comparisons.
 */
@Slf4j
@UtilityClass
public class CurrencyParser {

    /**
     * Parses a currency-formatted string into a double.
     *
     * @param raw the raw text from the UI, e.g. "$1,250.00" or "-50.00"
     * @return numeric value as a double
     * @throws NumberFormatException if the string cannot be parsed
     */
    public static double parse(String raw) {
        if (raw == null || raw.isBlank()) {
            log.warn("CurrencyParser received null/blank input — defaulting to 0.0");
            return 0.0;
        }

        // Determine sign
        boolean negative = raw.contains("-");

        // Strip everything except digits, decimal point, and comma
        String cleaned = raw
            .replaceAll("[^\\d.,]", "")  // keep only digits, dot, comma
            .trim();

        if (cleaned.isBlank()) {
            log.warn("CurrencyParser: no numeric content found in '{}', returning 0.0", raw);
            return 0.0;
        }

        // Normalise: if both comma and dot present, the rightmost is the decimal separator
        double result;
        int lastDot   = cleaned.lastIndexOf('.');
        int lastComma = cleaned.lastIndexOf(',');

        if (lastDot > lastComma) {
            // Format: 1,250.00 — dot is decimal separator
            cleaned = cleaned.replace(",", "");
        } else if (lastComma > lastDot) {
            // Format: 1.250,00 — comma is decimal separator (European)
            cleaned = cleaned.replace(".", "").replace(",", ".");
        }
        // else: only one separator type present

        result = Double.parseDouble(cleaned);
        return negative ? -result : result;
    }
}
