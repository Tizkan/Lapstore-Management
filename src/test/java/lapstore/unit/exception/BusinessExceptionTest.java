package lapstore.unit.exception;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.exception.BusinessException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class BusinessExceptionTest {

    @Test
    void constructor_shouldPreserveMessageAndBeRuntimeException() {
        BusinessException ex = new BusinessException("Tồn kho không đủ.");

        assertThat(ex).isInstanceOf(RuntimeException.class);
        assertThat(ex.getMessage()).isEqualTo("Tồn kho không đủ.");
    }
}
