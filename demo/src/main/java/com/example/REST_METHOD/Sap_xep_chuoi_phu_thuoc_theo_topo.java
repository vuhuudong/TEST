package com.example.REST_METHOD;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class Sap_xep_chuoi_phu_thuoc_theo_topo {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "pCKVg3Bi";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay tasks va deps.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray tasks = data.getJSONArray("tasks");
        JSONArray deps = data.getJSONArray("deps");

        HashMap<String, Integer> inDegree = new HashMap<>();
        HashMap<String, ArrayList<String>> graph = new HashMap<>();

        // Khoi tao moi task co inDegree = 0 va danh sach ke rong.
        for (int i = 0; i < tasks.length(); i++) {
            String task = tasks.getString(i);
            inDegree.put(task, 0);
            graph.put(task, new ArrayList<>());
        }

        // Neu before -> after thi before phai dung truoc after.
        for (int i = 0; i < deps.length(); i++) {
            JSONObject dep = deps.getJSONObject(i);

            String before = dep.getString("before");
            String after = dep.getString("after");

            graph.get(before).add(after);
            inDegree.put(after, inDegree.get(after) + 1);
        }

        ArrayList<String> result = new ArrayList<>();
        ArrayList<String> used = new ArrayList<>();

        // Moi vong chon 1 task chua dung va khong con phu thuoc dau vao.
        while (result.size() < tasks.length()) {
            String current = "";

            for (int i = 0; i < tasks.length(); i++) {
                String task = tasks.getString(i);

                if (!used.contains(task) && inDegree.get(task) == 0) {
                    current = task;
                    break;
                }
            }

            if (current.equals("")) {
                break;
            }

            result.add(current);
            used.add(current);

            // Xoa anh huong cua current: cac task phia sau bot 1 phu thuoc.
            ArrayList<String> nextTasks = graph.get(current);
            for (int i = 0; i < nextTasks.size(); i++) {
                String next = nextTasks.get(i);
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
