package analysis;

import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import com.github.pemistahl.lingua.api.LanguageDetectorBuilder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.math3.stat.inference.ChiSquareTest;
import utils.Conversions;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;


public final class LangDetector {
    // Below this many letters a frequency test says nothing useful; the lingua detector is used instead.
    private static final int MIN_LETTERS_FOR_FREQUENCY_TEST = 20;
    private static final double SIGNIFICANCE_LEVEL = 0.01;
    // Letters expected fewer times than this are pooled into one bin: the chi-square
    // approximation is unreliable for small expected counts (e.g. one 'Q' in a short text).
    private static final double MIN_EXPECTED_PER_BIN = 5.0;
    // Decrypted text has its padding removed, so real text has almost no unprintable characters,
    // while random bytes decoded as ISO-8859-5 are about 25% control characters.
    private static final int MAX_UNPRINTABLE_PERCENT = 5;
    private static final Set<Language> SUPPORTED_LANGUAGES = Set.of(Language.RUSSIAN, Language.ENGLISH);
    private static final LanguageDetector detector = LanguageDetectorBuilder.fromAllLanguages().build();
    private static final Map<String, Double> russian = readCharMapFromResources(Language.RUSSIAN.name().toLowerCase());
    private static final Map<String, Double> english = readCharMapFromResources(Language.ENGLISH.name().toLowerCase());

    private static Map<String, Double> readCharMapFromResources(String language) {
        InputStream stream = LangDetector.class.getResourceAsStream("/languages/" + language + ".json");
        Type map = new TypeToken<HashMap<String, Double>>() {
        }.getType();
        if (stream == null) {
            System.err.println("LangDetector: /languages/" + language + ".json is not on the classpath, frequency test disabled");
            return Map.of();
        }
        else {
            return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), map);
        }
    }


    private static boolean isNonPrintable(String text) {
        List<Character> unprintable = new ArrayList<>();
        for (char ch : text.toCharArray()) {
            Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
            boolean control = Character.isISOControl(ch) && ch != '\n' && ch != '\r' && ch != '\t';
            if (control || (!Character.UnicodeBlock.CYRILLIC.equals(block) && !Character.UnicodeBlock.BASIC_LATIN.equals(block))) {
                unprintable.add(ch);
            }
        }
        return unprintable.size() * 100 > text.length() * MAX_UNPRINTABLE_PERCENT;
    }

    // True when the letter frequencies of the text are consistent with the language's
    // (the chi-square test cannot reject that the text follows this distribution).
    private static boolean proveLanguageAffinity(Map<String, Double> language, String text) {
        if (language.size() < 2) {
            return false;
        }
        String upperText = text.toUpperCase();
        List<String> chars = language.keySet().stream().sorted().collect(Collectors.toList());
        Map<String, Long> counts = new HashMap<>();
        for (int i = 0; i < upperText.length(); i++) {
            String ch = String.valueOf(upperText.charAt(i));
            if (language.containsKey(ch)) {
                counts.merge(ch, 1L, Long::sum);
            }
        }
        long letters = counts.values().stream().mapToLong(Long::longValue).sum();
        if (letters < MIN_LETTERS_FOR_FREQUENCY_TEST) {
            return false;
        }
        List<Double> expected = new ArrayList<>();
        List<Long> actual = new ArrayList<>();
        double rareExpected = 0;
        long rareActual = 0;
        for (String s : chars) {
            double e = language.get(s) * letters;
            long a = counts.getOrDefault(s, 0L);
            if (e < MIN_EXPECTED_PER_BIN) {
                rareExpected += e;
                rareActual += a;
            } else {
                expected.add(e);
                actual.add(a);
            }
        }
        if (rareExpected > 0) {
            expected.add(rareExpected);
            actual.add(rareActual);
        }
        if (expected.size() < 2) {
            return false;
        }
        return !new ChiSquareTest().chiSquareTest(
                expected.stream().mapToDouble(Double::doubleValue).toArray(),
                actual.stream().mapToLong(Long::longValue).toArray(),
                SIGNIFICANCE_LEVEL);
    }


    public static String detectLanguage(String text) {
        // text is already decoded (see isText); re-encoding it through the platform charset garbles Cyrillic
        String encoded = text;
        if (isNonPrintable(encoded)) {
            return null;
        }
        else if (proveLanguageAffinity(russian, encoded)) {
            return Language.RUSSIAN.name();
        }
        else if (proveLanguageAffinity(english, encoded)) {
            return Language.ENGLISH.name();
        }
        else {
            Language language = detector.detectLanguageOf(encoded);
            return language == Language.UNKNOWN || !SUPPORTED_LANGUAGES.contains(language) ? null : language.name();
        }
    }

    public static boolean isText(byte[] data) {
        return detectLanguage(Conversions.raw(data)) != null;
    }
}
