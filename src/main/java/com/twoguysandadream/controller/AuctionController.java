package com.twoguysandadream.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.google.common.base.Strings;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@Controller
public class AuctionController {

    private final AuctionUserRepository auctionUserRepository;

    @Value("${javascript.url}")
    private String javascriptUrl;

    @Value("${css.url:}")
    private String cssUrl;

    @Autowired
    public AuctionController(AuctionUserRepository auctionUserRepository) {
        this.auctionUserRepository = auctionUserRepository;
    }

    /**
     * Handle any request that is not handled by other controllers. This should handle all requests that are not
     * API requests and logon requests.
     */
    @GetMapping({"/", "/league/**"})
    public String home(Model model) {

        model.addAttribute("javascriptUrl", javascriptUrl);
        if (!Strings.isNullOrEmpty(cssUrl)) {
            model.addAttribute("cssUrl", cssUrl);
        }

        return "index";
    }

    @GetMapping("/myuser")
    @ResponseBody
    public AuctionUser myuser(@AuthenticationPrincipal Object user) {
        return auctionUserRepository.findOrCreate(user);
    }

    @GetMapping("/login")
    public String login() {

        return "login";
    }
}
