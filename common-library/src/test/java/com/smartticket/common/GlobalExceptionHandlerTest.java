package com.smartticket.common;

import com.smartticket.common.exception.ResourceNotFoundException;
import com.smartticket.common.response.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import org.springframework.http.MediaType;

import org.springframework.test.web.servlet.MockMvc;

import org.springframework.web.bind.annotation.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = GlobalExceptionHandlerTest.TestConfig.class
)
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import(TestController.class)
    static class TestConfig {
    }

    @RestController
    @RequestMapping("/test")
    static class TestController {

        @GetMapping("/success")
        ApiResponse<String> success() {

            return ApiResponse.success("Hello");
        }

        @GetMapping("/not-found")
        ApiResponse<String> notFound() {

            throw new ResourceNotFoundException(
                    "Customer",
                    "id",
                    101
            );
        }

        @PostMapping("/validate")
        ApiResponse<String> validate(
                @Valid @RequestBody TestRequest request
        ) {

            return ApiResponse.success(request.name());
        }

        @GetMapping("/unexpected")
        ApiResponse<String> unexpected() {

            throw new IllegalStateException(
                    "Internal implementation details"
            );
        }
    }

    record TestRequest(
            @NotBlank(message = "Name is required")
            String name
    ) {
    }

    @Test
    void shouldReturnSuccessResponse() throws Exception {

        mockMvc.perform(get("/test/success"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("Hello"));
    }

    @Test
    void shouldHandleResourceNotFound() throws Exception {

        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("COM_404"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldHandleValidationError() throws Exception {

        mockMvc.perform(
                        post("/test/validate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "name": ""
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("COM_422"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("Name is required"));
    }

    @Test
    void shouldHandleMalformedJson() throws Exception {

        mockMvc.perform(
                        post("/test/validate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{invalid-json")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("COM_400"));
    }

    @Test
    void shouldHideInternalExceptionDetails() throws Exception {

        mockMvc.perform(get("/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("COM_500"))
                .andExpect(jsonPath("$.message")
                        .value("An unexpected error occurred"));
    }
}