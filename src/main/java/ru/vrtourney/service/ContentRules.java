package ru.vrtourney.service;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
public final class ContentRules {
 private ContentRules(){}
 private static final Pattern UNSAFE=Pattern.compile("(?iu)<[^>]*>|javascript:|data:|https?://|www\\.|\\b(?:porn|nazi|terrorism|malware|phishing|casino|drugs)\\b|порн|наркот|экстрем|террор|суицид|казин|вредонос|фишинг");
 public static boolean safe(String s){return s!=null && !UNSAFE.matcher(Normalizer.normalize(s,Normalizer.Form.NFKC)).find() && s.codePoints().noneMatch(c -> Character.isISOControl(c) && c!='\n' && c!='\r' && c!='\t');}
 public static boolean tournament(String s){String v=s.toLowerCase(Locale.ROOT);return v.matches("(?s).*(tournament|championship|esports|competition|league|турнир|чемпионат|киберспорт).*");}
}
