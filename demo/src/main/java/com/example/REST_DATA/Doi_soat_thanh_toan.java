package com.example.REST_DATA;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class Doi_soat_thanh_toan {
    public static void main(String[] args) {

        // Thuc hien GET request de lay du lieu
        HttpResponse<JsonNode> rp = Unirest.get("http://36.50.135.242:2230" + "/api/rest/data")
                                                .queryString("studentCode", "B22DCVT149")
                                                .queryString("qCode", "NuhTKrZA")
                                                .asJson();

        // Xu ly phan hoi JSON
        JSONObject obj = rp.getBody().getObject();
        // lay requestId
        String requestId = obj.getString("requestId");
        // lay data la mot mang JSON
        JSONArray data = obj.getJSONArray("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        // Khởi tạo các biến để tính toán
        double capturedTotal = 0;
        double refundedTotal = 0;
        int failedCount = 0;

        // Duyet tung giao dich de tinh tong theo status
        for (int i = 0; i < data.length(); i++) {
            JSONObject transaction = data.getJSONObject(i);
            String status = transaction.getString("status");
            double amount = transaction.getDouble("amount");

            if (status.equals("CAPTURED")) {
                capturedTotal += amount;
            } else if (status.equals("REFUNDED")) {
                refundedTotal += amount;
            } else if (status.equals("FAILED")) {
                failedCount++;
            }
        }

        capturedTotal = Double.parseDouble(String.format("%.2f", capturedTotal));
        refundedTotal = Double.parseDouble(String.format("%.2f", refundedTotal));
        double netTotal = Double.parseDouble(String.format("%.2f", capturedTotal - refundedTotal));
        
        // Tao object answer theo yeu cau de bai
        JSONObject answer = new JSONObject();
        answer.put("capturedTotal", capturedTotal);
        answer.put("refundedTotal", refundedTotal);
        answer.put("netTotal", netTotal);
        answer.put("failedCount", failedCount);

        // Tao body submit
        JSONObject submitBody = new JSONObject();
        submitBody.put("studentCode", "B22DCVT149");
        submitBody.put("qCode", "NuhTKrZA");
        submitBody.put("requestId", requestId);
        submitBody.put("answer", answer);

        System.out.println("Submit JSON: " + submitBody.toString(4));

        // Gui POST request de nop ket qua
        HttpResponse<String> submit = Unirest.post("http://36.50.135.242:2230" + "/api/rest/data/submit")
                                                .header("Content-Type", "application/json")
                                                .body(submitBody.toString())
                                                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
