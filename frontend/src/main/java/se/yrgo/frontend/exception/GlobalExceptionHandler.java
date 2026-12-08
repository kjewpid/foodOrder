
package se.yrgo.frontend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleUserServiceUnavailable(
            UserServiceUnavailableException exception,
            Model model) {

        model.addAttribute("message", exception.getMessage());

        return "service-unavailable";
    }

    @ExceptionHandler(OrderServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleOrderServiceUnavailable(
            OrderServiceUnavailableException exception,
            Model model) {

        model.addAttribute("message", exception.getMessage());

        return "service-unavailable";
    }

    @ExceptionHandler(RestaurantServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String handleRestaurantServiceUnavailable(
            RestaurantServiceUnavailableException exception,
            Model model) {

        model.addAttribute("message", exception.getMessage());

        return "service-unavailable";
    }
}
