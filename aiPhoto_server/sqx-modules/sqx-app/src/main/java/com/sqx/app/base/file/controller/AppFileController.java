package com.sqx.app.base.file.controller;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用户端文件接口
 */
@Tag(name = "用户端-文件", description = "用户端-文件")
@RestController
@RequestMapping(BaseConstant.BASE_APP_PREFIX + "/file")
public class AppFileController {

    @Resource
    private FileService fileService;

    @Operation(summary = "远程图片代理")
    @GetMapping("proxy")
    public void proxy(@RequestParam String url, HttpServletResponse response) throws IOException {
        fileService.proxyImage(url, response);
    }
}
