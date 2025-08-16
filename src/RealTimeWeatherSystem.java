import org.json.JSONObject;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class RealTimeWeatherSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the name of city: ");
        String city = scanner.nextLine();

        try {
            String climateData = getClimateData(city);

            JSONObject json = new JSONObject(climateData);

            if (json.has("cod") && json.get("cod").toString().equals("404")) {
                System.out.println("City not found: " + json.getString("message"));
            } else {
                printClimateData(climateData);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

    }

    public static String getClimateData(String city) throws Exception {
        String apiKey = Files.readString(Paths.get("src/api-key.txt"), StandardCharsets.UTF_8).trim();
        String formatCityName = URLEncoder.encode(city, StandardCharsets.UTF_8);

        String apiUrl = "http://api.openweathermap.org/data/2.5/weather?q="
                + formatCityName
                + "&appid=" + apiKey
                + "&units=metric&lang=pt_br";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    public static void printClimateData(String climateData) throws Exception {
        JSONObject json = new JSONObject(climateData);

        String city = json.getString("name");
        String country = json.getJSONObject("sys").getString("country");

        String condition = json.getJSONArray("weather")
                .getJSONObject(0)
                .getString("description");

        int humidity = json.getJSONObject("main").getInt("humidity");
        float temperature = (float) json.getJSONObject("main").getDouble("temp");

        // OpenWeather retorna timestamp em "dt"
        long timestamp = json.getLong("dt");
        String dateHour = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss")
                .format(new java.util.Date(timestamp * 1000));

        System.out.println("City: " + city);
        System.out.println("Country: " + country);
        System.out.println("Condition: " + condition);
        System.out.println("Humidity: " + humidity + "%");
        System.out.println("Temperature: " + temperature + "°C");
        System.out.println("Date: " + dateHour);
    }


}
