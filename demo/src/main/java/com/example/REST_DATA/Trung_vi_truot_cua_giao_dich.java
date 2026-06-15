package com.example.REST_DATA;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class Trung_vi_truot_cua_giao_dich {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "8e5DOOkU";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay values va windowSize.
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
        int windowSize = data.getInt("windowSize");

        ArrayList<String> result = new ArrayList<>();

        // Moi lan lay windowSize phan tu lien tiep de tao mot cua so.
        for (int i = 0; i <= values.length() - windowSize; i++) {
            ArrayList<Integer> window = new ArrayList<>();

            // Dua cac so trong cua so hien tai vao ArrayList.
            for (int j = i; j < i + windowSize; j++) {
                window.add(values.getInt(j));
            }

            // Sap xep cua so de tim trung vi.
            Collections.sort(window);

            double median;
            if (windowSize % 2 == 1) {
                // Neu so phan tu le, lay phan tu o giua.
                median = window.get(windowSize / 2);
            } else {
                // Neu so phan tu chan, lay trung binh 2 phan tu o giua.
                int left = window.get(windowSize / 2 - 1);
                int right = window.get(windowSize / 2);
                median = (left + right) / 2.0;
            }

            result.add(String.format(Locale.US, "%.2f", median));
            
        }

        String answer = String.join(",", result);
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
