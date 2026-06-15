package com.example.REST_CHARACTER;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;

public class Khop_nhieu_mau_trong_log {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "myRqzPNl";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay text va patterns.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/character")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        String text = data.getString("text");
        JSONArray patterns = data.getJSONArray("patterns");

        ArrayList<String> result = new ArrayList<>();

        // Duyet tung pattern de dem so lan xuat hien trong text.
        for (int i = 0; i < patterns.length(); i++) {
            String pattern = patterns.getString(i);
            int count = 0;

            // Thu dat pattern vao tung vi tri trong text.
            for (int j = 0; j <= text.length() - pattern.length(); j++) {
                String sub = text.substring(j, j + pattern.length());

                if (sub.equals(pattern)) {
                    count++;
                }
            }

            result.add(pattern + "=" + count);
        }

        String answer = String.join("|", result);
        System.out.println("Answer: " + answer);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("requestId", requestId);
        kq.put("answer", answer);

        HttpResponse<String> submit = Unirest.post(host + "/api/rest/character/submit")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
