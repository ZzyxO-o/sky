package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@RequestMapping("/admin/common")
@RestController
public class CommonController {
    @Autowired
    private AliOssUtil aliOssUtil;

    /**
     *
     * @param file
     * @return
     */
    @PostMapping("upload")
    public Result fileUpload(MultipartFile file) {
        //完成文件上传
        //获取原始文件名
        String originalFilename = file.getOriginalFilename();
        log.info("原始文件名" + originalFilename);
        //获取文件后缀名
        String substring = originalFilename.substring(originalFilename.lastIndexOf("."));
        String objectName = UUID.randomUUID().toString() + substring;
        String url = null;
        try {
            url = aliOssUtil.upload(file.getBytes(), objectName);
        } catch (IOException e) {
            log.error("文件上传失败", e.getMessage());
            return Result.error("文件上传失败");
        }
        return Result.success(url);
    }
}
