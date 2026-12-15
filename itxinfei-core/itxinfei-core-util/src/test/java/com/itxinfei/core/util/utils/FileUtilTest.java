package com.itxinfei.core.util.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link FileUtil} 单元测试
 *
 * @author mr.g
 */
class FileUtilTest {

    @Test
    @DisplayName("文件名称清洗：去掉路径与上级目录标记")
    void safeFileName() {
        assertEquals("passwd.xlsx", FileUtil.safeFileName("../../etc/passwd.xlsx"));
        assertEquals("passwd.xlsx", FileUtil.safeFileName("..\\..\\windows\\passwd.xlsx"));
        assertEquals("passwd.xlsx", FileUtil.safeFileName("passwd.xlsx"));
        assertEquals("", FileUtil.safeFileName(".."));
        assertEquals("", FileUtil.safeFileName(""));
        assertEquals("", FileUtil.safeFileName(null));
    }

    @Test
    @DisplayName("上传文件不会写出到目标目录之外")
    void saveFileCannotEscapeSavePath(@TempDir Path tempDir) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "../../evil.xlsx",
                "application/vnd.ms-excel", "demo".getBytes());

        File saved = FileUtil.saveFile(file, "xlsx", tempDir.toString());

        assertTrue(saved.exists());
        assertEquals("evil.xlsx", saved.getName());
        assertTrue(saved.getAbsolutePath().startsWith(tempDir.toAbsolutePath().toString()));
        // 文件必须落在 savePath/日期目录 下
        assertEquals(tempDir.toAbsolutePath().normalize(),
                saved.getParentFile().getParentFile().toPath().toAbsolutePath().normalize());
    }
}
