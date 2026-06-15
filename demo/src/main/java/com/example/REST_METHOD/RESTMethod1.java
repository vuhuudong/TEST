package com.example.REST_METHOD;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTMethod1 {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "z60Cvo0r";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> response = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation

        String requestId = obj.getString("requestId");

        JSONObject answer = new JSONObject();
        answer.put("status", "ACTIVE");
        answer.put("activatedBy", stuID);
        answer.put("auditNote", "manual-review-ok");

        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", stuID);
        submitBody.put("qCode", qCode);
        submitBody.put("answer", answer);
        
        HttpResponse<JsonNode> submit = Unirest.put(
                host + "/api/rest/method/" + requestId)
                .header("Content-Type", "application/json")
                .body(submitBody.toString(3))
                .asJson();
        System.out.println("Submit Response: " + submit.getBody());
    }
}
