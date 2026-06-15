package com.example.test;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTHeader {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "EKMAjP7L";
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
        System.out.println(obj.toString()); // Pretty print with indentation

        JSONObject answer = new JSONObject();
        answer.put("studentCode", stuID);
        answer.put("qCode", qCode);
        answer.put("requestId", requestId);

        HttpResponse<String> submit = Unirest.post(host + "/api/rest/header/submit")
                .header("Content-Type", "application/json")
                .header("X-Checksum", checksum)
                .body(answer.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());

        }
    }
