package com.example.REST_DATA;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class Top_K_ma_giao_dich_xuat_hien_nhieu_nhat {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "FUjZhOuk";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay codes va k.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/data")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray codes = data.getJSONArray("codes");
        int k = data.getInt("k");

        HashMap<String, Integer> countMap = new HashMap<>();

        // Dem so lan xuat hien cua tung ma.
        for (int i = 0; i < codes.length(); i++) {
            String code = codes.getString(i);

            if (countMap.containsKey(code)) {
                countMap.put(code, countMap.get(code) + 1);
            } else {
                countMap.put(code, 1);
            }
        }

        ArrayList<String> listCode = new ArrayList<>(countMap.keySet());

        // Sap xep: tan suat cao hon dung truoc.
        // Neu tan suat bang nhau, ma nho hon theo tu dien dung truoc.
        for (int i = 0; i < listCode.size() - 1; i++) {
            for (int j = i + 1; j < listCode.size(); j++) {
                String codeI = listCode.get(i);
                String codeJ = listCode.get(j);

                int countI = countMap.get(codeI);
                int countJ = countMap.get(codeJ);

                // Doi cho neu codeJ tot hon codeI.
                if (countJ > countI || (countJ == countI && codeJ.compareTo(codeI) < 0)) {
                    listCode.set(i, codeJ);
                    listCode.set(j, codeI);
                }
            }
        }

        ArrayList<String> result = new ArrayList<>();

        // Lay k ma dau tien sau khi da sap xep.
        for (int i = 0; i < k && i < listCode.size(); i++) {
            String code = listCode.get(i);
            result.add(code + "=" + countMap.get(code));
        }

        String answer = String.join("|", result);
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
