package com.example.springboot.controller;

import cn.hutool.core.lang.UUID;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Consult;
import com.example.springboot.service.ConsultService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/consult")
public class ConsultController {

    @Autowired
    private ConsultService consultService;

    // ================== 【图片上传接口：/consult/upload】 ==================
    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        Map<String, Object> map = new HashMap<>();
        if (file.isEmpty()) {
            map.put("code", 500);
            map.put("msg", "上传失败，文件不能为空");
            return map;
        }

        try {
            // 1. 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID() + suffix;

            // 2. 保存到项目目录下的 upload 文件夹
            String filePath = System.getProperty("user.dir") + "/upload/";
            File folder = new File(filePath);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // 3. 写入文件
            file.transferTo(new File(folder, fileName));

            // 4. 返回图片路径（存入数据库的就是这个）
            map.put("code", 200);
            map.put("url", "/upload/" + fileName);
            return map;

        } catch (Exception e) {
            e.printStackTrace();
            map.put("code", 500);
            map.put("msg", "上传异常");
            return map;
        }
    }

    // 1. 用户提交咨询（含图片）
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Consult consult) {
        Map<String, Object> map = new HashMap<>();
        boolean res = consultService.add(consult);
        if (res) {
            map.put("code", 200);
            map.put("msg", "提交成功");
        } else {
            map.put("code", 500);
            map.put("msg", "提交失败");
        }
        return map;
    }

    // 2. 用户查看自己的咨询（含药师回复）
    @GetMapping("/myList")
    public Map<String, Object> myList(@RequestParam Integer userId) {
        Map<String, Object> map = new HashMap<>();
        List<Consult> list = consultService.getMyList(userId);
        map.put("code", 200);
        map.put("data", list);
        return map;
    }

    // 3. 药师查看所有咨询 + 回复
    @GetMapping("/allList")
    public Map<String, Object> allList() {
        Map<String, Object> map = new HashMap<>();
        List<Consult> list = consultService.getAllList();
        map.put("code", 200);
        map.put("data", list);
        return map;
    }

    // 4. 药师回复
    @PostMapping("/reply")
    public Map<String, Object> reply(@RequestBody Map<String, Object> map) {
        Integer id = (Integer) map.get("id");
        String reply = (String) map.get("reply");

        Map<String, Object> res = new HashMap<>();
        boolean result = consultService.reply(id, reply);
        if (result) {
            res.put("code", 200);
            res.put("msg", "回复成功");
        } else {
            res.put("code", 500);
            res.put("msg", "回复失败");
        }
        return res;
    }


    // 5. 药师和用户的删除操作
    @PostMapping("/delete")
    public Result delete(Integer id) {
        consultService.deleteById(id);
        return Result.success("删除成功");
    }

    // 6. 检查用户是否有针对某药品的已回复咨询
    @GetMapping("/hasApprovedConsult")
    public Result hasApprovedConsult(@RequestParam Integer userId, @RequestParam Integer goodsId) {
        boolean hasApproved = consultService.hasApprovedConsult(userId, goodsId);
        return Result.success(hasApproved);
    }
}
