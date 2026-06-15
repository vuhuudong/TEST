package com.example.REST_CHARACTER;

import kong.unirest.*;
import kong.unirest.json.JSONObject;

public class Khoang_cach_chinh_sua_nho_nhat {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "IDE2X7r0";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay source va target.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/character")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        String source = data.getString("source");
        String target = data.getString("target");

        String a = source;
        String b = target;

        int[][] dp = new int[a.length() + 1][b.length() + 1];

        // dp[i][j] = so thao tac it nhat de doi i ky tu dau cua a thanh j ky tu dau cua b.
        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    // Hai ky tu giong nhau thi khong can them thao tac.
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    // Neu khac nhau, chon cach re nhat trong 3 cach: xoa, them, thay.
                    int delete = dp[i - 1][j] + 1;
                    int insert = dp[i][j - 1] + 1;
                    int replace = dp[i - 1][j - 1] + 1;

                    dp[i][j] = Math.min(delete, Math.min(insert, replace));
                }
            }
        }

        int answer = dp[a.length()][b.length()];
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
