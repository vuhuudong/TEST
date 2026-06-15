package com.example.REST_CHARACTER;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public class Gom_tu_theo_dang_anagram {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "XKSoCc35";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay danh sach words.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/character")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray words = data.getJSONArray("words");
        Map<String, ArrayList<String>> groups = new TreeMap<>();

        // Cac tu la anagram se co key giong nhau sau khi sap xep ky tu.
        for (int i = 0; i < words.length(); i++) {
            String word = words.getString(i);
            char[] chars = word.toCharArray();
            Arrays.sort(chars);
            String key = new String(chars);

            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }
            groups.get(key).add(word);
        }

        ArrayList<String> result = new ArrayList<>();

        // Sap xep tung nhom theo thu tu tu dien, roi noi bang dau phay.
        for (ArrayList<String> group : groups.values()) {
            Collections.sort(group);
            result.add(String.join(",", group));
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
