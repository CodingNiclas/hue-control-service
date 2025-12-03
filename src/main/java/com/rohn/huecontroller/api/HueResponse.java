package com.rohn.huecontroller.api;

import java.util.List;

/** HUE API V2 HTTP Responses */
public class HueResponse <T> {

    private List<String> errors;
    private List<T> data;


    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }



}
