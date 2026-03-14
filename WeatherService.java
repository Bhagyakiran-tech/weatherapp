import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherService {
    private static final String API_KEY = "fdce09a9ee796ebfb74cc929434a35cd";

    public static String getWeatherSummaryJson(String city) throws Exception {
        String rawJson = fetchWeatherRawJson(city);

        String cityName = extractJsonValue(rawJson, "\"name\":\"");
        String weatherDesc = extractJsonValue(rawJson, "\"description\":\"");
        String temp = extractJsonValue(rawJson, "\"temp\":");
        String humidity = extractJsonValue(rawJson, "\"humidity\":");
        String windSpeed = extractJsonValue(rawJson, "\"speed\":");

        return "{\n" +
                "  \"city\": \"" + escapeJson(cityName) + "\"," +
                "\n  \"conditions\": \"" + escapeJson(weatherDesc) + "\"," +
                "\n  \"temperature\": " + temp + "," +
                "\n  \"humidity\": " + humidity + "," +
                "\n  \"windSpeed\": " + windSpeed + "\n}";
    }

    private static String fetchWeatherRawJson(String city) throws Exception {
        String urlString = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&appid=" + API_KEY + "&units=metric";

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();

        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        return response.toString();
    }

    private static String extractJsonValue(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) {
            return "N/A";
        }

        int start = idx + key.length();
        boolean quoted = key.endsWith("\"");

        if (quoted) {
            int end = json.indexOf("\"", start);
            if (end == -1) {
                return "N/A";
            }
            return json.substring(start, end);
        }

        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (!(Character.isDigit(c) || c == '.' || c == '-' || c == '+')) {
                break;
            }
            end++;
        }
        return json.substring(start, end);
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
