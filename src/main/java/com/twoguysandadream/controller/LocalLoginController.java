package com.twoguysandadream.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * The sign-in chooser for local development. It links to the WireMock-backed OAuth registrations.
 */
@Controller
@Profile("local")
public class LocalLoginController {

    @GetMapping("/local/login")
    public String login() {

        return "local-login";
    }
}
