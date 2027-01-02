package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.controller.GlobalExceptionHandler;
import lapstore.exception.BusinessException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Tag("unit")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusinessException_shouldReturn404ForNotFoundAnd400ForOtherBusinessErrors() {
        MockHttpServletResponse resp404 = new MockHttpServletResponse();
        ExtendedModelMap model404 = new ExtendedModelMap();
        assertThat(handler.handleBusinessException(new BusinessException("Không tìm thấy hóa đơn."), resp404, model404))
            .isEqualTo("error/error");
        assertThat(resp404.getStatus()).isEqualTo(404);
        assertThat(model404.get("errorMessage")).isEqualTo("Không tìm thấy hóa đơn.");

        MockHttpServletResponse resp400 = new MockHttpServletResponse();
        ExtendedModelMap model400 = new ExtendedModelMap();
        assertThat(handler.handleBusinessException(new BusinessException("Dữ liệu không hợp lệ."), resp400, model400))
            .isEqualTo("error/error");
        assertThat(resp400.getStatus()).isEqualTo(400);
    }

    @Test
    void handleTypeMismatchAndDataIntegrity_shouldReturn400WithoutExposingStacktrace() {
        MockHttpServletResponse respType = new MockHttpServletResponse();
        ExtendedModelMap modelType = new ExtendedModelMap();
        MethodArgumentTypeMismatchException mismatch =
            new MethodArgumentTypeMismatchException("abc", Long.class, "id", null, new NumberFormatException("abc"));
        assertThat(handler.handleTypeMismatch(mismatch, respType, modelType)).isEqualTo("error/error");
        assertThat(respType.getStatus()).isEqualTo(400);

        MockHttpServletResponse respIntegrity = new MockHttpServletResponse();
        ExtendedModelMap modelIntegrity = new ExtendedModelMap();
        assertThat(handler.handleDataIntegrity(new DataIntegrityViolationException("too long"), respIntegrity, modelIntegrity))
            .isEqualTo("error/error");
        assertThat(respIntegrity.getStatus()).isEqualTo(400);
    }
}
