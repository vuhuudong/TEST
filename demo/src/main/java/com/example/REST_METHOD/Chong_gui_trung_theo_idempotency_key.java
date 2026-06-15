package com.example.REST_METHOD;

import kong.unirest.*;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

import java.util.ArrayList;

public class Chong_gui_trung_theo_idempotency_key {
    public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "aXC7x1hB";
        String host = "http://36.50.135.242:2230";

        // Goi GET de lay capacity va requests.
        HttpResponse<JsonNode> rp = Unirest.get(host + "/api/rest/method")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = rp.getBody().getObject();
        String requestId = obj.getString("requestId");
        JSONObject data = obj.getJSONObject("data");
        System.out.println("Request ID: " + requestId);
        System.out.println("Data: " + data.toString(4));

        int capacity = data.getInt("capacity");
        JSONArray requests = data.getJSONArray("requests");

        ArrayList<String> accepted = new ArrayList<>();
        ArrayList<String> cacheKeys = new ArrayList<>();

        // Duyet request theo dung thu tu server tra ve.
        for (int i = 0; i < requests.length(); i++) {
            JSONObject req = requests.getJSONObject(i);
            String id = req.getString("id");
            String key = req.getString("key");

            if (cacheKeys.contains(key)) {
                // Key đã có trong cache => nhận request có id này, nhưng không thêm key vào cache vì đã tồn tại.
                // Đưa key lên cuối list để đánh dấu là mới nhất.
                cacheKeys.remove(key);
                cacheKeys.add(key);
            } else {
                // Key chua co trong cache => nhan request dau tien cua key nay.
                accepted.add(id);
                cacheKeys.add(key);

                // Neu cache vuot capacity thi xoa key cu nhat o dau list.
                if (cacheKeys.size() > capacity) {
                    cacheKeys.remove(0);
                }
            }
        }

        String answer = String.join(",", accepted);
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
