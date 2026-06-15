package com.example.REST_METHOD;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Mo_phong_may_trang_thai_huu_han {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "pD4luvLS";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay du lieu bai toan.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        // Lay requestId va data tu response.
        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        String currentState = data.getString("initialState");
        JSONArray events = data.getJSONArray("events");
        JSONArray transitionsArray = data.getJSONArray("transitions");

        Map<String, String> transitions = new HashMap<>();

        // Luu transition vao Map.
        // Vi du key = "INIT|start", value = "ACTIVE".
        for (int i = 0; i < transitionsArray.length(); i++) {
            JSONObject t = transitionsArray.getJSONObject(i);

            String from = t.getString("from");
            String event = t.getString("event");
            String to = t.getString("to");

            transitions.put(from + "|" + event, to);
        }

        // Mo phong may trang thai theo tung event.
        for (int i = 0; i < events.length(); i++) {
            String event = events.getString(i);
            String key = currentState + "|" + event;

            if (transitions.containsKey(key)) {
                currentState = transitions.get(key);
            }
        }

        String answer = currentState;
        System.out.println("Answer: " + answer);

        // Tao body de nop ket qua.
        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("answer", answer);

        // PUT len /api/rest/method/{requestId}.
        HttpResponse<String> submit = Unirest.put(host + "/api/rest/method/" + requestId)
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
