package com.example.REST_OBJECT;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class Tim_duong_chi_phi_thap_giua_cac_nut {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "8pt7aE8S";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay nodes, edges, start, end.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/object")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        JSONArray nodes = data.getJSONArray("nodes");
        JSONArray edges = data.getJSONArray("edges");
        String start = data.getString("start");
        String end = data.getString("end");

        HashMap<String, Integer> dist = new HashMap<>();
        HashMap<String, String> previous = new HashMap<>();
        ArrayList<String> used = new ArrayList<>();

        // Ban dau moi node co khoang cach rat lon.
        for (int i = 0; i < nodes.length(); i++) {
            String node = nodes.getString(i);
            dist.put(node, Integer.MAX_VALUE);
            previous.put(node, "");
        }
        dist.put(start, 0);

        // Dijkstra: moi vong chon node chua dung co dist nho nhat.
        while (used.size() < nodes.length()) {
            String current = "";
            int bestDist = Integer.MAX_VALUE;

            for (int i = 0; i < nodes.length(); i++) {
                String node = nodes.getString(i);

                if (!used.contains(node) && dist.get(node) < bestDist) {
                    current = node;
                    bestDist = dist.get(node);
                }
            }

            if (current.equals("")) {
                break;
            }

            used.add(current);

            // Cap nhat cac canh di ra tu current.
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.getJSONObject(i);

                String from = edge.getString("from");
                String to = edge.getString("to");
                int weight = edge.getInt("weight");

                if (from.equals(current)) {
                    int newDist = dist.get(current) + weight;

                    if (newDist < dist.get(to)) {
                        dist.put(to, newDist);
                        previous.put(to, current);
                    }
                }
            }
        }

        // Truy vet duong di tu end ve start.
        ArrayList<String> path = new ArrayList<>();
        String cur = end;

        while (!cur.equals("")) {
            path.add(0, cur);

            if (cur.equals(start)) {
                break;
            }

            cur = previous.get(cur);
        }

        String answer = dist.get(end) + "|" + String.join("->", path);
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
