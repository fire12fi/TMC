package com.example.springboot.controller;

import com.example.springboot.common.Result;
import com.example.springboot.entity.Collect;
import com.example.springboot.service.CollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collect")
public class CollectController {

    @Autowired
    private CollectService collectService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody Collect collect) {
        collectService.save(collect);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result update(@RequestBody Collect collect) {
        collectService.update(collect);
        return Result.success();
    }


    /**
     * 取消收藏（同时支持 GET + DELETE 请求）
     * 用户端：DELETE
     * 管理端：GET
     * 两端通用！
     */
    /**
     * 取消收藏（用户端 + 管理端 通用）
     */
    @RequestMapping(value = "/delete", method = {RequestMethod.GET, RequestMethod.DELETE})
    public Result delete(
            @RequestParam(required = false) Integer goodsId,
            @RequestParam(required = false) Integer id  // 管理端用收藏ID
    ) {
        try {
            // 管理端：按收藏记录 ID 删除
            if (id != null && id > 0) {
                collectService.removeById(id);
                return Result.success("取消收藏成功");
            }

            // 用户端：按 goodsId + userId 删除
            if (goodsId == null || goodsId <= 0) {
                return Result.error("商品ID不能为空");
            }
            collectService.remove(goodsId);
            return Result.success("取消收藏成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取消收藏失败：" + e.getMessage());
        }
    }

    /**
     * 查询全部数据
     */
    @GetMapping("/selectAll")
    public Result selectAll() {
        return Result.success(collectService.selectAll());
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {
        return Result.success(collectService.selectById(id));
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "") String name,
                             @RequestParam Integer pageNum,
                             @RequestParam Integer pageSize) {
        return Result.success(collectService.selectPage(pageNum, pageSize, name));
    }

    /**
     * 我的收藏
     */
    @GetMapping("/myCollect")
    public Result myCollect(){
        return Result.success(collectService.myCollect());
    }
}