package com.example.ontap;
import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.*;
import java.util.Collections;

public class Trung_vi_truot_cua_giao_dich {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "8e5DOOkU";
        String host = "http://36.50.135.242:2230";

        HttpResponse<JsonNode> rp  = Unirest.get(host+"/api/rest/data")
                .queryString("studentCode",stuID)
                .queryString("qCode",qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        int windowSize = data.getInt("windowSize");
        JSONArray values = data.getJSONArray("values");

        StringBuilder result = new StringBuilder();
        for(int i=0;i<=values.length()-windowSize;i++){

            ArrayList<Integer> window = new ArrayList<>();

            for(int j=i;j<i+windowSize;j++){
                window.add(values.getInt(j));
            }
            Collections.sort(window);

            double trungvi = 0;
            if(windowSize %2 == 1){
                trungvi = window.get(windowSize/2);
            }
            else{
                int dau = window.get(windowSize/2-1);
                int cuoi = window.get(windowSize/2);
                trungvi = (dau+cuoi)/2.0; 
            }
            result.append(String.format("%.2f", trungvi)).append(",");
        }
        
        JSONObject kq = new JSONObject();
        kq.put("studentCode",stuID);
        kq.put("qCode",qCode);
        kq.put("requestId",requestId);
        kq.put("answer",result.substring(0,result.length()-1));

        HttpResponse<JsonNode> sb = Unirest.post(host + "/api/rest/data/submit")
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asJson();
        System.out.println("Submit Response: " + sb.getBody());

    }
}
