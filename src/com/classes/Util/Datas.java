package com.classes.Util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.Locale;

/** Utilitário para datas/horas no padrão brasileiro (Aula 11 - Datas). */
public final class Datas {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    /** STRICT: rejeita datas inexistentes, como 31/02/2026. */
    public static final DateTimeFormatter DATA_BR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private Datas() {
    }

    public static String formatar(LocalDate data) {
        return data == null ? "-" : data.format(DATA_BR);
    }

    public static String formatar(LocalTime hora) {
        return hora == null ? "-" : hora.format(HORA);
    }

    public static LocalDate lerData(String texto) throws DateTimeParseException {
        return LocalDate.parse(texto.trim(), DATA_BR);
    }

    public static LocalTime lerHora(String texto) throws DateTimeParseException {
        return LocalTime.parse(texto.trim(), HORA);
    }

    /** Ex.: "sábado" */
    public static String diaDaSemana(LocalDate data) {
        return data.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR);
    }

    /** Ex.: "sáb" */
    public static String diaDaSemanaCurto(LocalDate data) {
        return data.getDayOfWeek().getDisplayName(TextStyle.SHORT, PT_BR).replace(".", "");
    }

    public static String nomeDoDia(DayOfWeek dia) {
        return dia.getDisplayName(TextStyle.FULL, PT_BR);
    }

    /** Ex.: "dezembro" */
    public static String nomeDoMes(int mes) {
        return Month.of(mes).getDisplayName(TextStyle.FULL, PT_BR);
    }
}
