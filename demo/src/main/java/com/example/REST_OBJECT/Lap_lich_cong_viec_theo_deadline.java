package com.example.REST_OBJECT;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;

public class Lap_lich_cong_viec_theo_deadline {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "uWqGjubE";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay danh sach job.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/object")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray jobs = data.getJSONArray("jobs");
        ArrayList<JSONObject> list = new ArrayList<>();

        for (int i = 0; i < jobs.length(); i++) {
            list.add(jobs.getJSONObject(i));
        }

        // Sap xep job theo end tang dan.
        // Job nao ket thuc som hon thi dua len truoc.
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                JSONObject jobI = list.get(i);
                JSONObject jobJ = list.get(j);

                if (jobI.getInt("end") > jobJ.getInt("end")) {
                    list.set(i, jobJ);
                    list.set(j, jobI);
                }
            }
        }

        ArrayList<String> selected = new ArrayList<>();
        int lastEnd = Integer.MIN_VALUE;

        // Chon job nao bat dau sau hoac bang thoi diem ket thuc job truoc.
        for (JSONObject job : list) {
            int start = job.getInt("start");
            int end = job.getInt("end");

            if (start >= lastEnd) {
                selected.add(job.getString("id"));
                lastEnd = end;
            }
        }

        String answer = String.join(",", selected);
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
