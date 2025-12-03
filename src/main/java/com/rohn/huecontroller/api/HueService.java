package com.rohn.huecontroller.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
public class HueService {
    BridgeConnectionManager bridgeConnection;

    HttpHeaders headers;
    HueSSLService sslService;

    public HueService() {
        bridgeConnection = new BridgeConnectionManager("./src/main/resources/bridge/bridge_secrets.json");
        bridgeConnection.load();

       //define apikey headers and ssl service
        this.headers = new HttpHeaders();
        headers.set("hue-application-key", bridgeConnection.getApiKey());
        this.sslService = new HueSSLService();
    }

    public List<HueLight> getAllLights() throws Exception {
        var httpEntity = new HttpEntity<>("body", headers);

        String url = bridgeConnection.getAddress()+"/clip/v2/resource/light";
        var resp = sslService.hueRestTemplate().exchange(url, HttpMethod.GET, httpEntity, String.class);

        ObjectMapper mapper = new ObjectMapper();
        HueResponse<HueLight> lightResponse = mapper.readValue(resp.getBody(), new TypeReference<>(){});

        return lightResponse.getData();
    }

    public String lightOn(String name, boolean state) throws Exception {
        var httpEntity = new HttpEntity<>("{\"on\":{\"on\":"+state+"}}", headers);
        String url = bridgeConnection.getAddress()+"/clip/v2/resource/light/"+name;

        return sslService.hueRestTemplate().exchange(url, HttpMethod.PUT, httpEntity, String.class).toString();
    }




    /** Sends a request to the HUE V2 API using the specified parameters:
     * @param endpoint api endpoint such as `/clip/v2/resource/light`
     * @param httpMethod HTTP Method of request (such as GET, PUT, POST)
     * @param body the body of the request
     * @param responseType the type to which incoming data is parsed
     * @return the response of the API*/
    public <R> HueResponse<R> sendRequest(String endpoint, HttpMethod httpMethod, String body, Class<R> responseType){
        try {
            var httpEntity = new HttpEntity<>(body, headers);

            String url = bridgeConnection.getAddress()+endpoint;
            ObjectMapper mapper = new ObjectMapper();

            var resp = sslService.hueRestTemplate().exchange(url, httpMethod, httpEntity, String.class);

            JavaType responseTypeReference = mapper.getTypeFactory()
                    .constructParametricType(HueResponse.class, responseType);

            // Parse the response
            HueResponse<R> response = mapper.readValue(resp.getBody(), responseTypeReference);

            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public HueResponse<?> sendPutRequest(String endpoint, String body){
        try {
            var httpEntity = new HttpEntity<>(body, headers);

            String url = bridgeConnection.getAddress()+endpoint;

            var resp = sslService.hueRestTemplate().exchange(url, HttpMethod.PUT, httpEntity, String.class);

            ObjectMapper mapper = new ObjectMapper();

            return mapper.readValue(resp.getBody(), new TypeReference<>(){});
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    static void main() {
        System.out.println("starting phillips-hue connection.");
        HueService service = new HueService();

        HueResponse<HueLight> response = service.sendRequest("/clip/v2/resource/light",HttpMethod.GET,"",HueLight.class);
        
        for(HueLight hl : response.getData()){
            System.out.println("Found Light with ID="+hl.getId());
        }

        var offResp = service.sendPutRequest("/clip/v2/resource/light/"+response.getData().getFirst().getId(),"{\"on\":{\"on\": true}}");
        System.out.println(offResp.getData().getFirst().toString());
    }


}
