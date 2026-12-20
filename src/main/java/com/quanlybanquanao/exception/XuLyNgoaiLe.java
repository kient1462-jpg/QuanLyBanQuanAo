package com.quanlybanquanao.exception;

import jakarta.servlet.http.*;
import org.slf4j.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;
import java.net.URI;
import java.util.Map;

@ControllerAdvice
public class XuLyNgoaiLe {
    private static final Logger log = LoggerFactory.getLogger(XuLyNgoaiLe.class);

    @ExceptionHandler(Exception.class)
    public Object xuLy(Exception ex, HttpServletRequest req, HttpServletResponse res) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) throw ex;
        HttpStatus ma = HttpStatus.BAD_REQUEST;
        String tb;
        if (ex instanceof NghiepVuException) tb = ex.getMessage();
        else if (ex instanceof KhongTimThayException) { ma = HttpStatus.NOT_FOUND; tb = ex.getMessage(); }
        else if (ex instanceof MaxUploadSizeExceededException) tb = "Ảnh tải lên vượt quá 5MB.";
        else if (ex instanceof DataIntegrityViolationException)
            tb = "Không thể lưu: dữ liệu bị trùng, không hợp lệ hoặc đang được sử dụng ở nơi khác.";
        else if (ex instanceof BindException || ex instanceof MethodArgumentTypeMismatchException) tb = "Dữ liệu nhập không hợp lệ.";
        else if (ex instanceof ErrorResponse er) {
            ma = HttpStatus.valueOf(er.getStatusCode().value());
            tb = ma == HttpStatus.NOT_FOUND ? "Không tìm thấy trang." : "Yêu cầu không hợp lệ.";
        } else {
            log.error("Lỗi hệ thống tại {}", req.getRequestURI(), ex);
            ma = HttpStatus.INTERNAL_SERVER_ERROR;
            tb = "Hệ thống gặp lỗi. Vui lòng thử lại sau.";
        }
        if (req.getRequestURI().startsWith(req.getContextPath() + "/api/"))
            return ResponseEntity.status(ma).body(Map.of("loi", tb));

        if ("POST".equals(req.getMethod()) && ma != HttpStatus.INTERNAL_SERVER_ERROR) {
            String ref = req.getHeader("Referer");
            if (ref != null) {
                URI u = URI.create(ref);
                String path = u.getRawPath() == null ? "/" : u.getRawPath().replaceAll("^/+", "/");
                RequestContextUtils.getOutputFlashMap(req).put("loi", tb);
                return new ModelAndView("redirect:" + path + (u.getRawQuery() == null ? "" : "?" + u.getRawQuery()));
            }
        }
        res.setStatus(ma.value());
        ModelAndView mv = new ModelAndView("loi");
        mv.addObject("thongBaoLoi", tb);
        mv.setStatus(ma);
        return mv;
    }
}
