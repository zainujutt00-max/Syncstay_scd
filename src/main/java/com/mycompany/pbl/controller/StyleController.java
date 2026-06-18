package com.mycompany.pbl.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mycompany.pbl.webview.SyncStayStyles;

@RestController
public class StyleController {

    @GetMapping(value = "/css/syncstay.css", produces = "text/css;charset=UTF-8")
    public String syncStayCss() {
        return SyncStayStyles.css();
    }
}
