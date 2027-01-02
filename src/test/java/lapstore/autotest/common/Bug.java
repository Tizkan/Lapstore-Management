package lapstore.autotest.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Thông tin để tự sinh bug report khi test tương ứng bị FAIL. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Bug {
    String id();

    String title();

    String preconditions();

    String[] steps();

    String expected();

    String impact();
}
