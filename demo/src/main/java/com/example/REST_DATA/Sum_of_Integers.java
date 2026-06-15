package com.example.REST_DATA;
import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;
public class Sum_of_Integers {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "zs9vgvKP";
        String host = "http://36.50.135.242:2230";
        HttpResponse<JsonNode> rp = Unirest.get(host+"/api/rest/data ")
                .queryString("studentCode",stuID)
                .queryString("qCode",qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONArray data = obj.getJSONArray("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        int sum=0;
        for(int i=0;i<data.length();i++){
            sum+=data.getInt(i);
        }
        JSONObject kq = new JSONObject();
        kq.put("studentCode",stuID);
        kq.put("qCode",qCode);
        kq.put("requestId",requestId);
        kq.put("answer",sum);

        HttpResponse<JsonNode> sb = Unirest.post(host + "/api/rest/data/submit ")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asJson();

        System.out.println("Submit Response: " + sb.getBody());
    }
}
