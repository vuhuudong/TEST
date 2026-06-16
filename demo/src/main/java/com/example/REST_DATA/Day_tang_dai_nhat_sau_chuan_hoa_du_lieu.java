package com.example.REST_DATA;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;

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

        // Chuẩn hóa dữ liệu: loại bỏ khoảng trắng và chuyển đổi sang số nguyên
        ArrayList<Integer> a = new ArrayList<>();
        for (int i = 0; i < values.length(); i++) {
            a.add(Integer.parseInt(values.get(i).toString().trim()));
        }

        // Tìm độ dài của dãy con tăng dài nhất bằng thuật toán nhị phân
        ArrayList<Integer> tails = new ArrayList<>();
        for (int x : a) {
            int pos = Collections.binarySearch(tails, x);

            if (pos < 0) {
                pos = -(pos + 1); // vị trí chèn
            }

            if (pos == tails.size()) {
                tails.add(x);
            } else {
                tails.set(pos, x);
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
