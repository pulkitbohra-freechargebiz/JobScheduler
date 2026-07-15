package com.JobSchedulingNotification.JobSchedulingProject.dto.response;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    @JsonInclude(JsonInclude.Include.ALWAYS)
    private ErrorDetails error;

    @JsonInclude(JsonInclude.Include.ALWAYS)
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(null, data);
    }

    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<>(new ErrorDetails(message, errorCode), null);
    }
}