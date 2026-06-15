package com.example.REST_CHARACTER;

import kong.unirest.*;
import kong.unirest.json.JSONObject;

public class Tim_mau_trong_log_bang_KMP {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "jYY3V8F2";
        String host = "http://36.50.135.242:2230";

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
        String pattern = data.getString("pattern");

        int answer = kmp(text, pattern);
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

    static int kmp(String text, String pattern) {
        if (pattern.length() == 0) {
            return 0;
        }

        int[] lps = new int[pattern.length()];
        for (int i = 1, len = 0; i < pattern.length();) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else if (len > 0) {
                len = lps[len - 1];
            } else {
                lps[i] = 0;
                i++;
            }
        }

        for (int i = 0, j = 0; i < text.length();) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++;
                j++;

                if (j == pattern.length()) {
                    String tuDauDenHetPattern = text.substring(0, i);
                    char[] mangKyTu = tuDauDenHetPattern.toCharArray();
                    char[] mangPattern = pattern.toCharArray();
                    return mangKyTu.length - mangPattern.length;
                }
            } else if (j > 0) {
                j = lps[j - 1];
            } else {
                i++;
            }
        }

        return -1;
    }
}
