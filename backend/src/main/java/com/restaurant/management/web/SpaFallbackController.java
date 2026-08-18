package com.restaurant.management.web;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * The React frontend (built into src/main/resources/static) handles its
 * own routing in the browser via React Router — paths like "/menu" or
 * "/orders" don't exist as real server-side pages, they're just React
 * rendering a different component for that URL.
 *
 * That works fine when navigating by clicking links inside the app. But
 * if someone directly types "http://localhost:8080/menu" or refreshes
 * that page, Spring Boot looks for a matching controller or static file,
 * finds neither, and would normally show an error page. This controller
 * catches that error and forwards to index.html instead, so React Router
 * gets a chance to render the right page from the URL.
 */
@Controller
public class SpaFallbackController implements ErrorController {

    @RequestMapping("/error")
    public String handleError() {
        return "forward:/index.html";
    }
}
