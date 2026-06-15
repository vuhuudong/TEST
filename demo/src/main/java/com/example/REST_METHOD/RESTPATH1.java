package com.example.REST_METHOD;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTPATH1 {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "Fbe6zAMa";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(
                host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(2));

        String requestId = obj.getString("requestId");
        JSONArray data = obj.getJSONArray("data");
        int MaxOverdueId = Integer.MIN_VALUE;
        String customerId = "";
        int page = 1;
        for (int i = 0; i < data.length(); i++) {
           if(data.getJSONObject(i).getString("status").equals("OVERDUE")){
                int overdueAmount = data.getJSONObject(i).getInt("overdueAmount");
                if (overdueAmount > MaxOverdueId) {
                    MaxOverdueId = overdueAmount;
                    customerId = data.getJSONObject(i).getString("customerId");
                    page = data.getJSONObject(i).getInt("page");
                }
            }
        }
        
        HttpResponse<String> submit = Unirest.get(host + "/api/rest/path/" + customerId)
                .header("Content-Type", "application/json")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .queryString("requestId", requestId)
                .queryString("status", "OVERDUE")
                .queryString("page", page)
                .asString();

            System.out.println("Submit Response: " + submit.getBody());


    }
}
