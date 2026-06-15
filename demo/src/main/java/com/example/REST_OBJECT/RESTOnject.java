package com.example.REST_OBJECT;

import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;
import kong.unirest.json.JSONObject;

public class RESTOnject {
     public static void main(String[] args) {
        String stuID = "B22DCVT149";
        String qCode = "BkILvROj";
        String host = "http://36.50.135.242:2230";

         HttpResponse<JsonNode> response = Unirest.get(
                host + "/api/rest/object")
                .queryString("studentCode", stuID)
                .queryString("qCode", qCode)
                .asJson();

        JSONObject obj = response.getBody().getObject();
        System.out.println("Response JSON:");
        System.out.println(obj.toString(4)); // Pretty print with indentation
        
        String requestId = obj.getString("requestId");
        JSONObject dataArray = obj.getJSONObject("data");

        
        String name = dataArray.getString("name");
        float price = dataArray.getFloat("price");
        float taxRate = dataArray.getFloat("taxRate");
        float discount = dataArray.getFloat("discount");
        float finalPrice =  price * (1 + taxRate / 100) * (1 - discount / 100);
        finalPrice = Math.round(finalPrice * 100f) / 100f;
        System.out.println("Final Price: " + finalPrice);

        // Tạo JSON body cho answer object
        JSONObject answerObject = new JSONObject();
            answerObject.put("name", name);
            answerObject.put("price", price);
            answerObject.put("taxRate", taxRate);
            answerObject.put("discount", discount);
            answerObject.put("finalPrice", finalPrice);

        // Tạo JSON body cho request
        JSONObject submitBody = new JSONObject();
            submitBody.put("studentCode", stuID);
            submitBody.put("qCode", qCode);
            submitBody.put("requestId", requestId);
            submitBody.put("answer", answerObject);

        System.out.println("Submit JSON:");
        System.out.println(submitBody.toString(4));


            HttpResponse<String> submit = Unirest.post(
                            host + "/api/rest/object/submit")
                    .header("Content-Type", "application/json")
                    .body(submitBody.toString())
                    .asString();

            System.out.println("Submit Response: " + submit.getBody());
    }
}
