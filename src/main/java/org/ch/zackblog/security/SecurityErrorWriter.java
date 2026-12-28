package org.ch.zackblog.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.ch.zackblog.vo.ErrorVO;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class SecurityErrorWriter {

    private final JsonMapper jsonMapper;

    public void write(
            HttpServletResponse response,
            int code,
            String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ErrorVO errorVO = new ErrorVO(code, msg);

        response.getWriter().write(
                jsonMapper.writeValueAsString(errorVO)
        );

    }
}
