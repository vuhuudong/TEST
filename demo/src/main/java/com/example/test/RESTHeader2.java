package com.example.test;
import java.nio.charset.StandardCharsets;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class RESTHeader2 {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "WOajRSC3";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(host + "/api/rest/header")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();
        JSONObject obj = response.getBody().getObject();

        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation
        String nonce = data.getString("nonce");
        String signingKey = data.getString("signingKey");
        JSONArray events = data.getJSONArray("events");

        StringBuilder sb = new StringBuilder();
        for(int i=0;i<events.length();i++){
            if(i>0) sb.append("|");
            sb.append(events.get(i));
        }
        String payload = nonce + ":"  + sb.toString() + ":" + stuID.toUpperCase();
        System.out.println("Payload: " + payload);

        try {
            String signature =  hmacSha256(signingKey, payload);
            System.out.println("Signature: " + signature);

            // Phase 2 - Submit signature
            JSONObject answer = new JSONObject();
            answer.put("studentCode", stuID);
            answer.put("qCode", qCode);
            answer.put("requestId", requestId);

            HttpResponse<String> submit = Unirest.post(host + "/api/rest/header/submit")
                    .header("Content-Type", "application/json")
                    .header("X-Signature", signature)
                    .body(answer.toString())
                    .asString();

            System.out.println("Submit Response: " + submit.getBody());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String hmacSha256(
            String key,
            String data)
            throws Exception {

        Mac mac =
                Mac.getInstance(
                        "HmacSHA256");

        SecretKeySpec secretKey =
                new SecretKeySpec(
                        key.getBytes(
                                StandardCharsets.UTF_8),
                        "HmacSHA256");

        mac.init(secretKey);

        byte[] hash =
                mac.doFinal(
                        data.getBytes(
                                StandardCharsets.UTF_8));

        StringBuilder sb =
                new StringBuilder();

        for (byte b : hash) {
            sb.append(
                    String.format(
                            "%02x",
                            b));
        }

        return sb.toString();
    }
}
