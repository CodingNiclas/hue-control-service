package com.rohn.huecontroller.api;
import com.fasterxml.jackson.annotation.JsonProperty;

public class HueLight {
    @JsonProperty("id")
    private String id;
    // id_v1
    // owner
    // "metadata": {"name": "L2", "archetype": "sultan_bulb", "function": "mixed" },
    // "product_data": {"function": "mixed"}
    // "identify" :{}
    // service_id: 0
    private boolean on; // "on": { "on": false }
    // "dimming"

    public String getId(){
        return id;
    }
}

