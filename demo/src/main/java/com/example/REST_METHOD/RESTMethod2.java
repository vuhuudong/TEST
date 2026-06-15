package com.example.REST_METHOD;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTMethod2 {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "4xuoieG4";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> response = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation
        String requestId = obj.getString("requestId");

        JSONObject dataArray = obj.getJSONObject("data");
        String etag = dataArray.getString("etag");
        System.out.println(etag);

        JSONObject answer = new JSONObject();
        answer.put("status","RESOLVED");

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", stuID);
        submitBody.put("qCode", qCode);
        submitBody.put("answer", answer);

        HttpResponse<JsonNode> submit = Unirest.patch(
                host + "/api/rest/method/" + requestId)
                .header("Content-Type", "application/json")
                .header("If-Match", etag)
                .body(submitBody.toString())
                .asJson();
        System.out.println("Submit Response: " + submit.getBody());

    }
}
