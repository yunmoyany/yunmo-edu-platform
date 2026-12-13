package com.yunmo.edu.controller;

import com.yunmo.edu.pojo.Result;
import com.yunmo.edu.utils.AliyunOSSOperator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 文件上传接口安全校验单元测试(不连 OSS,OSS 客户端用 Mockito 打桩)
 *
 * <p>覆盖:空文件拒绝、非法扩展名拒绝(防可执行文件)、超过 10MB 拒绝、合法图片放行。</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UploadControllerTest {

    private static final long MAX_SIZE = 10L * 1024 * 1024;

    @Mock
    private AliyunOSSOperator aliyunOSSOperator;

    @InjectMocks
    private UploadController uploadController;

    private static MockMultipartFile file(String originalFilename, byte[] content) {
        return new MockMultipartFile("file", originalFilename, "application/octet-stream", content);
    }

    // ==================== 拒绝场景 ====================

    @Test
    @DisplayName("上传: file 为 null 直接拒绝,不触碰 OSS")
    void rejectsNullFile() throws Exception {
        Result result = uploadController.upload(null);

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("上传文件不能为空", result.getMsg()),
                () -> assertNull(result.getData())
        );
        verifyNoInteractions(aliyunOSSOperator);
    }

    @Test
    @DisplayName("上传: 空文件(0 字节)拒绝,不触碰 OSS")
    void rejectsEmptyFile() throws Exception {
        Result result = uploadController.upload(file("avatar.png", new byte[0]));

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("上传文件不能为空", result.getMsg())
        );
        verifyNoInteractions(aliyunOSSOperator);
    }

    @Test
    @DisplayName("上传: 文件名为空/无扩展名拒绝")
    void rejectsMissingFileNameOrExtension() throws Exception {
        Result blankName = uploadController.upload(file("   ", new byte[]{1, 2, 3}));
        Result noName = uploadController.upload(file(null, new byte[]{1, 2, 3}));
        Result noExtension = uploadController.upload(file("README", new byte[]{1, 2, 3}));
        Result dotAtEnd = uploadController.upload(file("avatar.", new byte[]{1, 2, 3}));

        assertAll(
                () -> assertEquals("文件名不合法", blankName.getMsg()),
                () -> assertEquals("文件名不合法", noName.getMsg()),
                () -> assertEquals(0, noExtension.getCode()),
                () -> assertEquals("仅支持 jpg、jpeg、png、gif、webp 格式的图片", noExtension.getMsg()),
                () -> assertEquals("仅支持 jpg、jpeg、png、gif、webp 格式的图片", dotAtEnd.getMsg())
        );
        verifyNoInteractions(aliyunOSSOperator);
    }

    @ParameterizedTest(name = "拒绝非法扩展名: {0}")
    @ValueSource(strings = {"shell.sh", "shell.bat", "muma.jsp", "page.html", "evil.svg", "app.js",
            "archive.zip", "doc.pdf", "avatar.png.js"})
    @DisplayName("上传: 非图片扩展名一律拒绝(防可执行文件/挂马载体)")
    void rejectsDangerousExtensions(String filename) throws Exception {
        Result result = uploadController.upload(file(filename, new byte[]{1, 2, 3}));

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("仅支持 jpg、jpeg、png、gif、webp 格式的图片", result.getMsg())
        );
        verify(aliyunOSSOperator, never()).upload(any(), anyString());
    }

    @Test
    @DisplayName("上传: 超过 10MB 拒绝,不触碰 OSS")
    void rejectsOversizedFile() throws Exception {
        byte[] tooBig = new byte[(int) MAX_SIZE + 1];
        Result result = uploadController.upload(file("big.png", tooBig));

        assertAll(
                () -> assertEquals(0, result.getCode()),
                () -> assertEquals("上传文件不能超过 10MB", result.getMsg())
        );
        verify(aliyunOSSOperator, never()).upload(any(), anyString());
    }

    // ==================== 放行场景 ====================

    @ParameterizedTest(name = "允许图片扩展名: {0}")
    @ValueSource(strings = {"avatar.jpg", "avatar.jpeg", "avatar.png", "avatar.gif", "avatar.webp",
            "AVATAR.PNG", "带中文的图片名.jpg"})
    @DisplayName("上传: 白名单图片格式放行,并把 url 返回前端")
    void allowsWhitelistedImages(String filename) throws Exception {
        when(aliyunOSSOperator.upload(any(), anyString()))
                .thenReturn("https://bucket.oss-cn-beijing.aliyuncs.com/2026/12/uuid.png");

        Result result = uploadController.upload(file(filename, new byte[]{1, 2, 3, 4}));

        assertAll(
                () -> assertEquals(1, result.getCode(), "code=1 成功"),
                () -> assertEquals("success", result.getMsg()),
                () -> assertEquals("https://bucket.oss-cn-beijing.aliyuncs.com/2026/12/uuid.png", result.getData())
        );
        verify(aliyunOSSOperator, times(1)).upload(any(), eq(filename));
    }

    @Test
    @DisplayName("上传: 恰好 10MB 的文件仍放行(边界值)")
    void allowsFileExactlyAtSizeLimit() throws Exception {
        when(aliyunOSSOperator.upload(any(), anyString())).thenReturn("https://bucket/x.png");

        Result result = uploadController.upload(file("edge.png", new byte[(int) MAX_SIZE]));

        assertEquals(1, result.getCode(), "10MB 整不算超限");
        verify(aliyunOSSOperator, times(1)).upload(any(), anyString());
    }

    // ==================== 扩展名工具方法 ====================

    @Test
    @DisplayName("extractExtension: 小写化、取最后一段、无扩展名返回空串")
    void extractExtensionHandlesEdgeCases() {
        assertAll(
                () -> assertEquals("png", UploadController.extractExtension("a.png")),
                () -> assertEquals("jpg", UploadController.extractExtension("A.PNG".replace("PNG", "jpg"))),
                () -> assertEquals("jpg", UploadController.extractExtension("a.tar.jpg"), "取最后一段"),
                () -> assertEquals("", UploadController.extractExtension("noext")),
                () -> assertEquals("", UploadController.extractExtension("trailing.")),
                () -> assertEquals("", UploadController.extractExtension("")),
                () -> assertEquals("", UploadController.extractExtension(null)),
                () -> assertNotNull(UploadController.extractExtension("a.PNG"))
        );
        assertEquals("png", UploadController.extractExtension("a.PNG"), "扩展名统一转小写");
    }
}
