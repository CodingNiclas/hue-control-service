package com.rohn.huecontroller;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class HueControllerApplication {

    public static void main(String[] args) {
        SpringApplication.run(HueControllerApplication.class, args);
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(value = "name", defaultValue = "World") String name) {
        return String.format("Hello %s!", name);
    }

@GetMapping("/jesusisking")
    public String jesusisking(){
        return "Jeder wird es seh’n:\n" +
                "Wir sind eine Stadt auf dem Berg,\n" +
                "weil wir erzähl’n\n" +
                "von dem Licht dieser Welt\n" +
                "Jesus is King\n" +
                "Die Welt hat viele Fragen,\n" +
                "sie suchen, und sie bleiben blind –\n" +
                "ohne Licht\n" +
                "Es gibt nur eine Antwort,\n" +
                "die sie zum Leben führen wird:\n" +
                "Jesus regiert\n" +
                "Jeder wird es seh’n:\n" +
                "Wir sind eine Stadt auf dem Berg,\n" +
                "weil wir erzähl’n\n" +
                "von dem Licht dieser Welt\n" +
                "Was auch kommt,\n" +
                "es bleibt besteh’n:\n" +
                "Jesus is King\n" +
                "Weil sein Geist auch in uns lebt,\n" +
                "bezeugen wir, was sein Wort spricht:\n" +
                "Jesus lebt!\n" +
                "Wir werden nicht verbergen,\n" +
                "dass seine Liebe allen gilt\n" +
                "und Rettung bringt\n" +
                "Wir glauben: Jesus ist Gottes Sohn –\n" +
                "dafür schämen wir uns nicht\n" +
                "Wir glauben, dass er starb und auferstand –\n" +
                "dafür schämen wir uns nicht\n" +
                "Wir glauben, dass er lebt und mit uns ist –\n" +
                "dafür schämen wir uns nicht\n" +
                "Wir glauben, dass er wiederkommen wird –\n" +
                "dafür schämen wir uns nicht";
}

}
