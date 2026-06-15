package com.example.test;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTHeader1 {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "Hlfvd3S0";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(host + "/api/rest/header")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        String checksum = response.getHeaders().getFirst("X-Checksum");
        System.out.println("Checksum: " + checksum);    
        JSONObject obj = response.getBody().getObject();
        String requestId = obj.getString("requestId");
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation

        JSONObject body = new JSONObject();
        body.put("studentCode", stuID);
        body.put("qCode", qCode);
        body.put("requestId", requestId);

        HttpResponse<JsonNode> submit = Unirest.post(host + "/api/rest/header/submit")
                .header("Content-Type", "application/json")
                .header("X-Checksum", checksum)
                .body(body.toString())
                .asJson();
        System.out.println("Submit Response: " + submit.getBody());

    }

}
