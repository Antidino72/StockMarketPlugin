package fr.antidino.stockMarket.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.antidino.stockMarket.StockMarket;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class FinnhubClient {

    private  String apiKey;
    private static final String BASE_URL = "https://finnhub.io/api/v1";

    public FinnhubClient(String apiKey) {
        this.apiKey = apiKey;
    }

    // Récupère le prix d'un symbole (ex: "AAPL", "TSLA")
    public StockMarket.StockPrice getQuote(String symbol) {
        String json = executeGet(BASE_URL + "/quote?symbol=" + symbol + "&token=" + apiKey);
        if (json == null) return null;

        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

            // Finnhub renvoie c=0 si le marché est fermé ou symbole inconnu
            if (obj.get("c").getAsDouble() == 0) return null;

            return new StockMarket.StockPrice(
                    symbol,
                    obj.get("c").getAsDouble(),   // prix actuel
                    obj.get("h").getAsDouble(),   // haut du jour
                    obj.get("l").getAsDouble(),   // bas du jour
                    obj.get("o").getAsDouble(),   // ouverture
                    obj.get("pc").getAsDouble()   // clôture précédente
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public void setApiKey(String apiKey) {
        apiKey = apiKey;
    }
    // GET générique — retourne le JSON brut sous forme de String
    private String executeGet(String targetURL) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(targetURL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");          // ← GET, pas POST !
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            if (status != 200) {
                System.err.println("[StockMarket] HTTP " + status + " for " + targetURL);
                return null;
            }

            BufferedReader rd = new BufferedReader(
                    new InputStreamReader(connection.getInputStream())
            );
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) {
                response.append(line);
            }
            rd.close();
            return response.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}