package com.example.REST_METHOD;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class Giai_quyet_phu_thuoc_theo_do_uu_tien_phien_ban {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "AvwCKYJl";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay modules va deps.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray modules = data.getJSONArray("modules");
        JSONArray deps = data.getJSONArray("deps");

        HashMap<String, Integer> version = new HashMap<>();
        HashMap<String, Integer> inDegree = new HashMap<>();
        HashMap<String, ArrayList<String>> graph = new HashMap<>();

        // Khoi tao thong tin cho tung module.
        for (int i = 0; i < modules.length(); i++) {
            JSONObject module = modules.getJSONObject(i);

            String id = module.getString("id");
            int ver = module.getInt("version");

            version.put(id, ver);
            inDegree.put(id, 0);
            graph.put(id, new ArrayList<>());
        }

        // before -> after nghia la before phai dung truoc after.
        for (int i = 0; i < deps.length(); i++) {
            JSONObject dep = deps.getJSONObject(i);

            String before = dep.getString("before");
            String after = dep.getString("after");

            graph.get(before).add(after);
            inDegree.put(after, inDegree.get(after) + 1);
        }

        ArrayList<String> result = new ArrayList<>();
        ArrayList<String> used = new ArrayList<>();

        while (result.size() < modules.length()) {
            String current = "";
            int bestVersion = -1;

            // Tim module chua dung, khong con phu thuoc, va co version cao nhat.
            for (int i = 0; i < modules.length(); i++) {
                String id = modules.getJSONObject(i).getString("id");

                if (!used.contains(id) && inDegree.get(id) == 0) {
                    if (version.get(id) > bestVersion) {
                        current = id;
                        bestVersion = version.get(id);
                    }
                }
            }

            if (current.equals("")) {
                break;
            }

            result.add(current);
            used.add(current);

            // Sau khi chon current, cac module phu thuoc vao current bot 1 canh vao.
            ArrayList<String> nextModules = graph.get(current);
            for (int i = 0; i < nextModules.size(); i++) {
                String next = nextModules.get(i);
                inDegree.put(next, inDegree.get(next) - 1);
            }
        }

        String answer = String.join(",", result);
        System.out.println("Answer: " + answer);

        JSONObject kq = new JSONObject();
        kq.put("studentCode", stuID);
        kq.put("qCode", qCode);
        kq.put("answer", answer);

        HttpResponse<String> submit = Unirest.put(host + "/api/rest/method/" + requestId)
                .header("Content-Type", "application/json")
                .body(kq.toString())
                .asString();

        System.out.println("Submit Response: " + submit.getBody());
    }
}
