package org.ch.zackblog.exception;

import lombok.extern.slf4j.Slf4j;
import org.ch.zackblog.vo.ErrorVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    //处理业务异常
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVO> handleResponseStatusException(
            ResponseStatusException e) {

        return ResponseEntity.status(e.getStatusCode())
                .body(new ErrorVO(
                        e.getStatusCode().value(),
                        e.getReason()
                ));
    }
    //处理DTO参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorVO> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {

        String msg = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("请求参数错误");

        return ResponseEntity.status(400)
                .body(new ErrorVO(400, msg));
    }
    //处理文件上传过大异常
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorVO> handleUploadSizeExceededException(
            MaxUploadSizeExceededException e) {

        return ResponseEntity.status(413)
                .body(new ErrorVO(413, "上传文件过大"));
    }

    //处理其他异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorVO> handleException(
            Exception e) {

        if (e instanceof ErrorResponse error
                && error.getStatusCode().is4xxClientError()){

            return ResponseEntity.status(error.getStatusCode())
                    .body(new ErrorVO(
                            error.getStatusCode().value(),
                            "请求处理失败"
                    ));
        }

        log.error("服务器异常", e);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorVO(500, "服务器内部错误"));
    }


}
