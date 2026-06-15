package com.example.REST_CHARACTER;

import kong.unirest.*;
import kong.unirest.json.JSONObject;

public class Che_du_lieu_nhay_cam_trong_log {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "PZfPlhRN";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay chuoi log.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/character")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        String data = obj.getString("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data);

        // Che email.
        String answer = data.replaceAll(
                "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",
                "[EMAIL]"
        );

        // Che so dien thoai Viet Nam: 10 chu so va bat dau bang 0.
        answer = answer.replaceAll(
                "\\b0\\d{9}\\b",
                "[PHONE]"
        );

        // Che token dang token=gia_tri.
        answer = answer.replaceAll(
                "token=[^|\\s]+",
                "token=[TOKEN]"
        );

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
