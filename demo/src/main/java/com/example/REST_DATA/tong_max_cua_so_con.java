package com.example.REST_DATA;
import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayDeque;

public class tong_max_cua_so_con {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "nViHxd7R";
        String host = "http://36.50.135.242:2230";
        HttpResponse<JsonNode> rp = Unirest.get(host+"/api/rest/data")
                .queryString("studentCode",stuID)
                .queryString("qCode",qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString());

        JSONArray arr = data.getJSONArray("values");
        int k = data.getInt("k");
        int n = arr.length();
        if (k > n) {
            k = n;
        }

        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefix[i + 1] = prefix[i] + arr.getInt(i);
        }

        long max = Long.MIN_VALUE;
        ArrayDeque<Integer> deque = new ArrayDeque<>();
        deque.addLast(0);

        for (int i = 1; i < prefix.length; i++) {
            while (!deque.isEmpty() && deque.peekFirst() < i - k) {
                deque.removeFirst();
            }

            long tong = prefix[i] - prefix[deque.peekFirst()];
            if (tong > max) {
                max = tong;
            }

            while (!deque.isEmpty() && prefix[deque.peekLast()] >= prefix[i]) {
                deque.removeLast();
            }
            deque.addLast(i);
        }

        System.out.println("Answer: " + max);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("requestId", requestId);
        kq.put("answer", max);

        HttpResponse<String> submit = Unirest.post(host+ "/api/rest/data/submit")
                .header("Content-Type","application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
