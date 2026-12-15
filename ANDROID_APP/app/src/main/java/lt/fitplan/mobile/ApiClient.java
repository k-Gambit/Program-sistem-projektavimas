package lt.fitplan.mobile;

import android.util.Base64;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

// HTTP užklausos siunčiamos iš foninės gijos, ne iš UI.
final class ApiClient {
    static final String BASE_URL = "http://10.0.2.2:8080/api";

    private final String authorization;

    ApiClient(String username, String password) {
        String credentials = username + ":" + password;
        authorization = "Basic " + Base64.encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    JSONObject me() throws Exception {
        return new JSONObject(request("GET", "/me", null));
    }

    JSONObject generate(JSONObject input) throws Exception {
        return new JSONObject(request("POST", "/plans", input));
    }

    org.json.JSONArray plans() throws Exception {
        return new org.json.JSONArray(request("GET", "/plans", null));
    }

    JSONObject plan(int id) throws Exception {
        return new JSONObject(request("GET", "/plans/" + id, null));
    }

    JSONObject updatePlan(int id, String text) throws Exception {
        return new JSONObject(request("PUT", "/plans/" + id,
                new JSONObject().put("planText", text)));
    }

    JSONObject settings() throws Exception {
        return new JSONObject(request("GET", "/settings", null));
    }

    JSONObject saveSettings(boolean useJ) throws Exception {
        return new JSONObject(request("PUT", "/settings",
                new JSONObject().put("bendraVpJ", useJ)));
    }

    private String request(String method, String path, JSONObject body) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", authorization);
            if (body != null) {
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bytes);
                }
            }
            int status = connection.getResponseCode();
            boolean success = status >= 200 && status < 300;
            String response = read(success ? connection.getInputStream() : connection.getErrorStream());
            if (!success) throw new ApiException(status, message(status, response));
            return response;
        } catch (SocketTimeoutException e) {
            throw new ApiException(0, "Serveris neatsako. Patikrinkite, ar veikia Docker konteineris.");
        } catch (IOException e) {
            throw new ApiException(0, "Nepavyko prisijungti prie serverio. Patikrinkite Docker ir interneto ryšį.");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private String read(InputStream input) throws IOException {
        if (input == null) return "";
        try (InputStream stream = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = stream.read(buffer)) != -1) out.write(buffer, 0, count);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private String message(int status, String body) {
        switch (status) {
            case 400:
                try {
                    return new JSONObject(body).optString("error", "Patikrinkite įvestus duomenis.");
                } catch (Exception ignored) {
                    return "Patikrinkite įvestus duomenis.";
                }
            case 401: return "Neteisingas vartotojo vardas arba slaptažodis.";
            case 403: return "Neturite teisės atlikti šio veiksmo.";
            case 404: return "Planas nerastas arba jums nepriklauso.";
            case 409: return "Duomenų konfliktas. Atnaujinkite ekraną ir bandykite dar kartą.";
            default: return "Serverio klaida (HTTP " + status + "). Bandykite dar kartą.";
        }
    }

    static final class ApiException extends Exception {
        final int status;
        ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
    }
}
