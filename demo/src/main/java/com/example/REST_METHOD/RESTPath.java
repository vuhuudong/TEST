package com.example.REST_METHOD;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTPath {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "IZIkomS2";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(
                host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4));
        String requestId = obj.getString("requestId");
        JSONArray dataArray = obj.getJSONArray("data");

        JSONObject product = dataArray.getJSONObject(0);
        int id = product.getInt("id");
        System.out.println("ID: " + id);

        HttpResponse<String> submit = Unirest.get(host + "/api/rest/path/" + id)
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .queryString("requestId", requestId)
                .queryString("currency", "USD")
                .asString();
                    

            System.out.println("Submit Response: " + submit.getBody());


    }
}
