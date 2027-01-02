package lapstore.controller;

import jakarta.servlet.http.HttpServletResponse;
import lapstore.exception.BusinessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex,
                                          HttpServletResponse response,
                                          Model model) {
        String message = ex.getMessage() != null ? ex.getMessage() : "Yêu cầu không hợp lệ.";
        boolean notFound = message.toLowerCase().contains("không tìm thấy");
        HttpStatus status = notFound ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        response.setStatus(status.value());
        model.addAttribute("statusCode", status.value());
        model.addAttribute("errorTitle", notFound ? "Không tìm thấy dữ liệu" : "Yêu cầu không hợp lệ");
        model.addAttribute("errorMessage", message);
        return "error/error";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                     HttpServletResponse response,
                                     Model model) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("statusCode", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("errorTitle", "Tham số không hợp lệ");
        model.addAttribute("errorMessage", "Định dạng dữ liệu trên đường dẫn hoặc biểu mẫu không đúng.");
        return "error/error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException ex,
                                      HttpServletResponse response,
                                      Model model) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("statusCode", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("errorTitle", "Dữ liệu không hợp lệ");
        model.addAttribute("errorMessage", "Dữ liệu nhập vượt quá giới hạn cho phép hoặc vi phạm ràng buộc hệ thống.");
        return "error/error";
    }
}
