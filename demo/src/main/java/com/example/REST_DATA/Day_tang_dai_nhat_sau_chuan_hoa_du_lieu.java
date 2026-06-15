package com.example.REST_DATA;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;

public class Day_tang_dai_nhat_sau_chuan_hoa_du_lieu {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "sfQmbxeF";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/data")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray values = data.getJSONArray("values");

        ArrayList<Integer> a = new ArrayList<>();
        
        for (int i = 0; i < values.length(); i++) {
            Object x = values.get(i);
            if (x instanceof Number) {
                a.add(((Number) x).intValue());
            } else {
                String s = x.toString().trim();
                if (!s.isEmpty()) {
                    a.add(Integer.parseInt(s));
                }
            }
        }

        ArrayList<Integer> tails = new ArrayList<>();
        for (int x : a) {
            int left = 0;
            int right = tails.size();

            while (left < right) {
                int mid = (left + right) / 2;
                if (tails.get(mid) < x) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }

            if (left == tails.size()) {
                tails.add(x);
            } else {
                tails.set(left, x);
            }
        }

        int answer = tails.size();
        System.out.println("Answer: " + answer);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("requestId", requestId);
        kq.put("answer", answer);

        HttpResponse<String> submit = Unirest.post(host + "/api/rest/data/submit")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
