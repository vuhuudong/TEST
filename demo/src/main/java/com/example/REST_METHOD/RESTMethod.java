package com.example.REST_METHOD;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTMethod {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "cuKjP3GM";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(
                host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation

        String requestId = obj.getString("requestId");

        JSONObject answer = new JSONObject();
        answer.put("status", "done");

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", stuID);
        submitBody.put("qCode", qCode);
        submitBody.put("answer", answer);

        HttpResponse<String> submit = Unirest.put(
                            host + "/api/rest/method/"+ requestId)
                    .header("Content-Type", "application/json")
                    .body(submitBody.toString())
                    .asString();

            System.out.println("Submit Response: " + submit.getBody());
    }
}
