package com.ducmanh.user_service.service;

import com.ducmanh.user_service.dto.request.IntrospectRequest;
import com.ducmanh.user_service.dto.request.LoginRequest;
import com.ducmanh.user_service.dto.request.LogoutRequest;
import com.ducmanh.user_service.dto.request.RefreshRequest;
import com.ducmanh.user_service.dto.response.AuthenticationResponse;
import com.ducmanh.user_service.dto.response.IntrospectResponse;
import com.nimbusds.jose.JOSEException;

import java.text.ParseException;

public interface AuthenticationService {
    AuthenticationResponse login(LoginRequest request);
    IntrospectResponse introspect(IntrospectRequest request) throws ParseException, JOSEException;
    void logout(LogoutRequest request) throws ParseException, JOSEException;
    AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException;
}
