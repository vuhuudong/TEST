package com.example.REST_OBJECT;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class RESTObject2 {

    public static void main(String[] args) {

        String studentCode = "B22DCVT149";
        String qCode = "tSXGgroo"; // thay bằng qCode đề bài
        String host = "http://36.50.135.242:2230";

        
        HttpResponse<JsonNode> response =
                Unirest.get(host + "/api/rest/object")
                        .queryString("studentCode", studentCode)
                        .queryString("qCode", qCode)
                        .asJson();

        JSONObject root = response.getBody().getObject();

        System.out.println("Response:");
        System.out.println(root.toString(4));

        String requestId = root.getString("requestId");

        JSONObject data = root.getJSONObject("data");

        String orderId = data.getString("orderId");
        double weightKg = data.getDouble("weightKg");
        int maxEtaDays = data.getInt("maxEtaDays");

        JSONArray quotes = data.getJSONArray("quotes");

        JSONObject bestQuote = null;
        double bestFee = Double.MAX_VALUE;
        double bestReliability = -1;

        
        for (int i = 0; i < quotes.length(); i++) {

            JSONObject quote = quotes.getJSONObject(i);

            int etaDays = quote.getInt("etaDays");

           
            if (etaDays > maxEtaDays) {
                continue;
            }

            double baseFee = quote.getDouble("baseFee");
            double perKgFee = quote.getDouble("perKgFee");

            double totalFee =baseFee + weightKg * perKgFee;

        
            totalFee =Math.round(totalFee * 100.0) / 100.0;

            double reliability =quote.getDouble("reliability");

            if (totalFee < bestFee) {

                bestFee = totalFee;
                bestReliability = reliability;
                bestQuote = quote;

            } else if (Math.abs(totalFee - bestFee) < 0.000001
                    && reliability > bestReliability) {

                bestReliability = reliability;
                bestQuote = quote;
            }
        }

        if (bestQuote == null) {
            System.out.println("Không có quote nào đạt SLA");
            return;
        }

        JSONObject answer = new JSONObject();

        answer.put("orderId", orderId);
        answer.put("carrier",
                bestQuote.getString("carrier"));
        answer.put("etaDays",
                bestQuote.getInt("etaDays"));
        answer.put("reliability",
                bestQuote.getDouble("reliability"));
        answer.put("totalFee", bestFee);

        JSONObject submitBody = new JSONObject();

        submitBody.put("studentCode", studentCode);
        submitBody.put("qCode", qCode);
        submitBody.put("requestId", requestId);
        submitBody.put("answer", answer);

        System.out.println("\nSubmit JSON:");
        System.out.println(submitBody.toString(4));

        HttpResponse<String> submitResponse =
                Unirest.post(host + "/api/rest/object/submit")
                        .header("Content-Type",
                                "application/json")
                        .body(submitBody.toString())
                        .asString();

        System.out.println("\nServer Response:");
        System.out.println(submitResponse.getBody());
    }
}
