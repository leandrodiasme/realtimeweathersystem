import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;


public class FreightSystem {
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your ZIP-CODE (Brazilian standard): ");
        String cep = scanner.nextLine();

        try{
            String addressData = getAddressData(cep); // get the response of api using the cep
            JSONObject json = new JSONObject(addressData);

            if(json.has("erro")){
                System.out.println(json.getString("Invalid ZIP-CODE"));
            }else{
                String state = json.getString("uf");
                String region = getRegionByState(state);

                Map<String, String> freightValues = new HashMap<>(); // Map to save the regions and prices
                freightValues.put("Norte", "R$100,00");
                freightValues.put("Nordeste", "R$80,00");
                freightValues.put("Centro-Oeste", "R$50,00");
                freightValues.put("Sudeste", "Frete Grátis");
                freightValues.put("Sul", "Frete Grátis");

                System.out.println("State: " + state);
                System.out.println("Region: " + region);
                System.out.println("Your Freight price will be: " + freightValues.get(region)); // passing the key to obtain the value
            }

        }catch(Exception e){
            System.out.println("Error: " + e);
        }

    }

    public static String getAddressData(String cep) throws Exception{
        String apiURL = "https://viacep.com.br/ws/" + cep + "/json/";
        HttpClient client = HttpClient.newHttpClient(); // Create the requisition
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(apiURL)).GET().build(); // the requistion
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString()); // the full response
        return response.body(); //only the body (content) of requistion
    }

    public static String getRegionByState(String state) {
        switch (state) {
            case "AC": case "AM": case "AP": case "PA": case "RO": case "RR": case "TO":
                return "Norte";
            case "AL": case "BA": case "CE": case "MA": case "PB": case "PE": case "PI": case "RN": case "SE":
                return "Nordeste";
            case "DF": case "GO": case "MT": case "MS":
                return "Centro-Oeste";
            case "ES": case "MG": case "RJ": case "SP":
                return "Sudeste";
            case "PR": case "RS": case "SC":
                return "Sul";
            default:
                return "Unknown";
        }
    }

}
