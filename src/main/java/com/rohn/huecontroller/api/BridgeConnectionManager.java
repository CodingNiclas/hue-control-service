package com.rohn.huecontroller.api;

import tools.jackson.databind.ObjectMapper;

import java.io.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public class BridgeConnectionManager {

    @JsonProperty("apiKey")
    private String apiKey;
    @JsonProperty("address")
    private String address;
    private String filePath;

    public BridgeConnectionManager() {}
    public BridgeConnectionManager(String path){
        this.filePath = path;
    }

    /*Getters and Setters*/
    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /* Functions for loading and saving */


    public void store(String apiKey, String address) {
        try (FileOutputStream fos = new FileOutputStream(filePath)){
            String output =
                    """
                    {
                        "apiKey": "%s",
                        "address": "%s"
                    }
                    """.formatted(apiKey,address);

            fos.write(output.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Loads itself from JSON file */
    public void load(){
        try(BufferedReader br = new BufferedReader(new FileReader(filePath))){
            ObjectMapper mapper = new ObjectMapper();
            BridgeConnectionManager clone = mapper.readValue(br.readAllAsString(),this.getClass());
            this.apiKey = clone.apiKey;
            this.address = clone.address;
        }catch (IOException e){
            e.printStackTrace();
        }
    }


    static void main() {
        BridgeConnectionManager ham = new BridgeConnectionManager("./src/main/resources/bridge_secrets.json");
        ham.store("BxZkuWBwDsFOOPEDJ3fLPUizMaNjz17Cx4zc2909","192.168.178.155");
    }
}