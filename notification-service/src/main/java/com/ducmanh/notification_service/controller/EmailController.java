package com.ducmanh.notification_service.controller;

import com.ducmanh.notification_service.dto.ApiResponse;
import com.ducmanh.notification_service.dto.request.SendEmailRequest;
import com.ducmanh.notification_service.dto.response.EmailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/email")
@RequiredArgsConstructor
public class EmailController {

    @PostMapping
    public ApiResponse<EmailResponse> sendEmail(@RequestBody SendEmailRequest request){

        return ApiResponse.builder()
                .result()
                .build();
    }

}
