package com.example.REST_OBJECT;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.Locale;

public class Chon_bao_gia_toi_uu_theo_phi_va_SLA {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "v4Xrdd2v";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay du lieu bao gia.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/object")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        double weightKg = data.getDouble("weightKg");
        int maxEtaDays = data.getInt("maxEtaDays");
        JSONArray quotes = data.getJSONArray("quotes");

        String bestCarrier = "";
        int bestEtaDays = 0;
        double bestFee = Double.MAX_VALUE;
        double bestReliability = -1;

        // Duyet tung bao gia.
        for (int i = 0; i < quotes.length(); i++) {
            JSONObject quote = quotes.getJSONObject(i);

            int etaDays = quote.getInt("etaDays");

            // Chi xet bao gia giao hang dung SLA.
            if (etaDays > maxEtaDays) {
                continue;
            }

            String carrier = quote.getString("carrier");
            double baseFee = quote.getDouble("baseFee");
            double perKgFee = quote.getDouble("perKgFee");
            double reliability = quote.getDouble("reliability");

            // Phi = phi co ban + can nang * phi moi kg.
            double fee = baseFee + weightKg * perKgFee;
            fee = Math.round(fee * 100.0) / 100.0;

            // Chon phi re nhat, neu bang phi thi chon reliability cao hon.
            if (fee < bestFee || (fee == bestFee && reliability > bestReliability)) {
                bestFee = fee;
                bestReliability = reliability;
                bestEtaDays = etaDays;
                bestCarrier = carrier;
            }
        }

        String answer = bestCarrier + "|" + String.format(Locale.US, "%.2f", bestFee) + "|" + bestEtaDays;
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
