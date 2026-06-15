package com.example.REST_OBJECT;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;

public class Chon_danh_sach_toi_uu_duoi_gioi_han_tai_nguyen {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "g3I9hfzl";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay capacity va items.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/object")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        int capacity = data.getInt("capacity");
        JSONArray items = data.getJSONArray("items");
        int n = items.length();

        // dp[i][w] = gia tri lon nhat khi xet i item dau tien voi suc chua w.
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            JSONObject item = items.getJSONObject(i - 1);
            int weight = item.getInt("weight");
            int value = item.getInt("value");

            for (int w = 0; w <= capacity; w++) {
                // Cach 1: khong chon item hien tai.
                dp[i][w] = dp[i - 1][w];

                // Cach 2: chon item hien tai neu con du suc chua.
                if (w >= weight) {
                    int newValue = dp[i - 1][w - weight] + value;

                    if (newValue > dp[i][w]) {
                        dp[i][w] = newValue;
                    }
                }
            }
        }

        // Truy vet de biet da chon item nao.
        ArrayList<String> selected = new ArrayList<>();
        int w = capacity;

        for (int i = n; i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                JSONObject item = items.getJSONObject(i - 1);

                selected.add(item.getString("id"));
                w = w - item.getInt("weight");
            }
        }

        Collections.reverse(selected);

        int totalValue = dp[n][capacity];
        String answer = String.join(",", selected) + "|" + totalValue;
        System.out.println("Answer: " + answer);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("requestId", requestId);
        kq.put("answer", answer);

        HttpResponse<String> submit = Unirest.post(host + "/api/rest/object/submit")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
