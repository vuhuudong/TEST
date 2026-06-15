package com.example.ontap;
import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class doi_soat_thanh_toan {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "NuhTKrZA";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/data")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();
        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONArray data = obj.getJSONArray("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        double capturedTotal = 0;
        double refundedTotal = 0;
        int failedCount = 0;

        for(int i=0;i<data.length();i++){
            JSONObject tran = data.getJSONObject(i);
            String status = tran.getString("status");
            if(status.equals("CAPTURED")){
                capturedTotal+=tran.getDouble("amount");
            } else if (status.equals("REFUNDED")) {
                refundedTotal+=tran.getDouble("amount");
            } else if (status.equals("FAILED")) {
                failedCount++;
            }
        }
        double netTotal = capturedTotal - refundedTotal;
        capturedTotal = Double.parseDouble(String.format("%.2f", capturedTotal));
        refundedTotal = Double.parseDouble(String.format("%.2f", refundedTotal));
        netTotal = Double.parseDouble(String.format("%.2f", netTotal)); 
      


        JSONObject answer = new JSONObject();
        answer.put("capturedTotal", capturedTotal);
        answer.put("refundedTotal", refundedTotal);
        answer.put("netTotal", netTotal);
        answer.put("failedCount", failedCount);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("requestId", requestId);     
        kq.put("answer", answer);
        HttpResponse<JsonNode> sb = Unirest.post(host + "/api/rest/data/submit")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asJson();
        System.out.println("Submit Response: " + sb.getBody());

    }
}
