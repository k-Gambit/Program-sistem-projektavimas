package lt.fitplan.mobile;

import org.json.JSONObject;

/** Prisijungusio naudotojo duomenys. Slaptažodis čia nelaikomas – jis tik ApiClient antraštėje. */
final class Session {
    final ApiClient api;
    final String username;
    final String clientId;
    final boolean admin;

    Session(ApiClient api, JSONObject account, String fallbackName) {
        this.api = api;
        this.username = account.optString("username", fallbackName);
        this.clientId = account.optString("clientId");
        this.admin = "ADMIN".equals(account.optString("role"));
    }

    /** Raktas vietinėje atmintyje: serveris + organizacija + plano ID. */
    String planKey(int planId) {
        return ApiClient.BASE_URL + ":" + clientId + ":" + planId;
    }
}
