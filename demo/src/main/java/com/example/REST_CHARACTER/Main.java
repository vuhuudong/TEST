package com.example.REST_CHARACTER;

import java.lang.reflect.Array;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class Main {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "PZfPlhRN";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> response = Unirest.get(
                host + "/api/rest/character")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

       
        JSONObject obj = response.getBody().getObject();

            String requestId = obj.getString("requestId");
            String data = obj.getString("data");

            System.out.println("Data gốc:");
            System.out.println(data);

            // Che email
            String result = data.replaceAll(
                    "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",
                    "[EMAIL]"
            );

            // Che số điện thoại VN 10 số bắt đầu bằng 0
            result = result.replaceAll(
                    "\\b0\\d{9}\\b",
                    "[PHONE]"
            );

            // Che token
            result = result.replaceAll(
                    "token=[^|\\s]+",
                    "token=[TOKEN]"
            );

            System.out.println("\nSau khi xử lý:");
            System.out.println(result);

            // Phase 2: Gửi kết quả
            JSONObject answer = new JSONObject();

            answer.put("studentCode", stuID);
            answer.put("qCode", qCode);
            answer.put("requestId", requestId);
            answer.put("answer", result);

            HttpResponse<String> submit = Unirest.post(
                            host + "/api/rest/character/submit")
                    .header("Content-Type", "application/json")
                    .body(answer.toString())
                    .asString();

            System.out.println("\nKết quả chấm:");
            System.out.println(submit.getBody());

    }
    
}
