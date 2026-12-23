package cricarena.services;

import cricarena.utils.Json;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

/**
 * Communicates with the CricArena PHP API running in XAMPP.
 *
 * The API URL can be overridden with -Dcricarena.api.url=http://localhost/your-folder/api.php.
 * Common XAMPP folder names are tried automatically when the default is not found.
 */
@SuppressWarnings("unchecked")
public class ApiClient {
    private static final String DEFAULT_API_URL = "http://localhost/cricarena_api/api.php";
    private static final List<String> FALLBACK_URLS = Arrays.asList(
            "http://localhost/php_api/api.php",
            "http://localhost/CricArena/php_api/api.php"
    );
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public static Map<String,Object> send(Map<String,Object> values) throws Exception {
        String body = toJson(values);
        List<String> urls = new ArrayList<>();
        String configured = System.getProperty("cricarena.api.url");
        if (configured != null && !configured.trim().isEmpty()) {
            urls.add(configured.trim());
        } else {
            urls.add(DEFAULT_API_URL);
            urls.addAll(FALLBACK_URLS);
        }

        List<String> failures = new ArrayList<>();
        for (String url : urls) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(12))
                        .header("Accept", "application/json")
                        .header("Content-Type", "application/json; charset=UTF-8")
                        .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<String> response = CLIENT.send(
                        request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                String responseBody = response.body() == null ? "" : response.body().trim();
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    try {
                        Object parsed = Json.parse(removeBom(responseBody));
                        if (parsed instanceof Map) {
                            Map<String,Object> result = (Map<String,Object>) parsed;
                            result.put("_api_url", url);
                            return result;
                        }
                        failures.add(url + " returned JSON that is not an object.");
                    } catch (RuntimeException parseError) {
                        failures.add(url + " did not return JSON (" + describeBody(responseBody) + ").");
                    }
                } else {
                    failures.add(url + " returned HTTP " + response.statusCode()
                            + " (" + describeBody(responseBody) + ").");
                }
            } catch (Exception ex) {
                failures.add(url + " (" + ex.getClass().getSimpleName() + ": "
                        + safeMessage(ex.getMessage()) + ")");
            }
        }

        throw new IllegalStateException(
                "CricArena could not reach a valid PHP API endpoint.\n"
                + String.join("\n", failures)
                + "\n\nCheck that Apache and MySQL are running and that api.php is inside "
                + "C:\\xampp\\htdocs\\cricarena_api\\ (or C:\\xampp\\htdocs\\php_api\\)."
                + "\nOpen http://localhost/cricarena_api/api.php in your browser to check the API.");
    }

    private static String removeBom(String value) {
        return value != null && !value.isEmpty() && value.charAt(0) == '\uFEFF'
                ? value.substring(1) : value;
    }

    private static String describeBody(String value) {
        if (value == null || value.isEmpty()) return "empty response";
        String compact = value.replaceAll("\\s+", " ");
        if (compact.length() > 180) compact = compact.substring(0, 180) + "...";
        return compact;
    }

    private static String safeMessage(String value) {
        return value == null || value.trim().isEmpty() ? "no details" : value.replace('\n', ' ');
    }

    public static Map<String,Object> request(String action, String token) {
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("action", action);
        if (token != null) map.put("token", token);
        return map;
    }

    public static String toJson(Object value) {
        if (value == null) return "null";
        if (value instanceof String) return "\"" + escape((String) value) + "\"";
        if (value instanceof Number || value instanceof Boolean) return value.toString();
        if (value instanceof Map) {
            StringJoiner joiner = new StringJoiner(",", "{", "}");
            ((Map<?,?>) value).forEach((key, item) ->
                    joiner.add(toJson(String.valueOf(key)) + ":" + toJson(item)));
            return joiner.toString();
        }
        if (value instanceof Iterable) {
            StringJoiner joiner = new StringJoiner(",", "[", "]");
            for (Object item : (Iterable<?>) value) joiner.add(toJson(item));
            return joiner.toString();
        }
        return toJson(value.toString());
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    public static boolean success(Map<String,Object> response) {
        return Boolean.TRUE.equals(response.get("success"));
    }

    public static String message(Map<String,Object> response) {
        Object message = response.get("message");
        return message == null ? "No message from server." : message.toString();
    }

    public static Map<String,Object> data(Map<String,Object> response) {
        Object data = response.get("data");
        return data instanceof Map ? (Map<String,Object>) data : new LinkedHashMap<>();
    }

    public static int number(Object value) {
        if (value instanceof Number) return ((Number) value).intValue();
        try { return Integer.parseInt(String.valueOf(value)); }
        catch (Exception ex) { return 0; }
    }
}
