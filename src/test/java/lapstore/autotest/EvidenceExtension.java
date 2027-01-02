package lapstore.autotest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** Test FAIL: chụp màn hình + tạo bug report. Luôn cập nhật bảng tổng hợp PASS/FAIL. */
public class EvidenceExtension implements AfterTestExecutionCallback {

    private static final Path DIR = Path.of("target", "bug-reports");
    private static final Map<String, String> RESULTS = new TreeMap<>();

    @Override
    public synchronized void afterTestExecution(ExtensionContext ctx) throws IOException {
        Files.createDirectories(DIR);
        String group = ctx.getRequiredTestClass().getSimpleName();
        String name = ctx.getDisplayName();
        String tc = name.split(" ")[0];
        Throwable error = ctx.getExecutionException().orElse(null);
        RESULTS.put(group + "|" + tc, error == null ? "PASS" : error instanceof AssertionError ? "FAIL" : "ERROR");
        writeSummary();
        if (error == null) return;

        String image = tc + ".png";
        try {
            var driver = ((BaseUiTest) ctx.getRequiredTestInstance()).driver;
            var shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(shot.toPath(), DIR.resolve(image), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            image = "(không chụp được: " + e.getClass().getSimpleName() + ")";
        }

        Bug bug = ctx.getRequiredTestMethod().getAnnotation(Bug.class);
        // Lỗi không phải assertion (timeout, không tìm thấy phần tử) có thể do môi trường hoặc script
        boolean confirmed = error instanceof AssertionError;
        StringBuilder s = new StringBuilder();
        s.append("# ").append(bug != null ? bug.id() + " - " + bug.title() : name).append("\n\n");
        if (!confirmed) s.append("> ERROR: cần chạy lại và kiểm tra thủ công trước khi kết luận là bug.\n\n");
        s.append("## 1. Environment (Môi trường)\n- OS: ").append(System.getProperty("os.name"))
            .append("\n- Browser: ").append("edge".equalsIgnoreCase(System.getProperty("browser")) ? "MS Edge" : "Chrome")
            .append("\n- Environment: Testing\n\n");
        s.append("## 2. Preconditions (Điều kiện trước khi kiểm thử)\n- ")
            .append(bug != null ? bug.preconditions() : "Ứng dụng đang chạy tại " + BaseUiTest.BASE).append("\n\n");
        s.append("## 3. Steps to Reproduce (Các bước tái hiện)\n");
        if (bug != null) {
            for (int i = 0; i < bug.steps().length; i++) s.append(i + 1).append(". ").append(bug.steps()[i]).append('\n');
        } else {
            s.append("1. Thực hiện test case ").append(tc).append(" (xem file TEST_CASES).\n");
        }
        s.append("\n## 4. Expected Result (Kết quả mong đợi)\n").append(bug != null ? bug.expected() : "Theo test case " + tc);
        s.append("\n\n## 5. Actual Result (Kết quả thực tế)\n").append(String.valueOf(error.getMessage()).split("\n")[0]);
        s.append("\n\n## 6. Impact (Mức độ ảnh hưởng)\n").append(bug != null ? bug.impact() : "Cần đánh giá");
        s.append("\n\n## 7. Evidence (Bằng chứng)\n").append(image.endsWith(".png") ? "![](" + image + ")" : image).append('\n');
        Files.writeString(DIR.resolve(tc + ".md"), s.toString(), StandardCharsets.UTF_8);
    }

    private void writeSummary() throws IOException {
        Map<String, int[]> groups = new TreeMap<>();
        RESULTS.forEach((key, result) -> {
            int[] c = groups.computeIfAbsent(key.split("\\|")[0], k -> new int[4]);
            c[0]++;
            c[result.equals("PASS") ? 1 : result.equals("FAIL") ? 2 : 3]++;
        });
        StringBuilder s = new StringBuilder("# Tổng hợp kết quả\n\n| Nhóm | Tổng | PASS | FAIL | ERROR |\n|---|---|---|---|---|\n");
        groups.forEach((g, c) -> s.append("| ").append(g).append(" | ").append(c[0]).append(" | ").append(c[1])
            .append(" | ").append(c[2]).append(" | ").append(c[3]).append(" |\n"));
        s.append("\n## Test không đạt\n");
        RESULTS.forEach((k, v) -> { if (!v.equals("PASS")) s.append("- ").append(k.replace("|", " / ")).append(": ").append(v).append('\n'); });
        Files.writeString(DIR.resolve("TONG_HOP.md"), s.toString(), StandardCharsets.UTF_8);
    }
}
