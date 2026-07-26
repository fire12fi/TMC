package com.example.springboot.controller;

import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.service.ChineseMedicineService;
import com.example.springboot.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 中药商品控制器
 */
@RestController
@RequestMapping("/goods")
public class ChineseMedicineController {


    @Autowired
    private ChineseMedicineService chineseMedicineService;

    /**
     * 新增中药
     */
    @PostMapping("/add")
    public Result add(@RequestBody ChineseMedicine chineseMedicine) {
        chineseMedicineService.save(chineseMedicine);
        return Result.success();
    }

    /**
     * 修改中药信息
     */
    @PutMapping("/update")
    public Result update(@RequestBody ChineseMedicine chineseMedicine) {
        chineseMedicineService.update(chineseMedicine);
        return Result.success();
    }

    /**
     * 删除中药
     */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam Integer id) {
        chineseMedicineService.remove(id);
        return Result.success();
    }

    /**
     * 查询全部中药数据
     */
    @GetMapping("/selectAll")
    public Result selectAll() {
        return Result.success(chineseMedicineService.selectAll());
    }

    /**
     * 根据ID查询中药
     */
    @GetMapping("/selectById")
    public Result selectById(@RequestParam Integer id) {

        // 1. 查询中药材信息（包含is_collect字段）
        ChineseMedicine medicine = chineseMedicineService.selectById(id);
        if (medicine == null) {
            return Result.error("中药材不存在");
        }
        // 2. 返回完整数据（包含isCollect）
        return Result.success(medicine);
    }

    /**
     * 分页查询中药（支持名称模糊查询）
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "") String name,
                             @RequestParam Integer pageNum,
                             @RequestParam Integer pageSize) {
        return Result.success(chineseMedicineService.selectPage(pageNum, pageSize, name));
    }

    @GetMapping("/times")
    public Result times() {
        return Result.success(chineseMedicineService.times());
    }

    /**
     * 热销商品
     */
    @GetMapping("/sales")
    public Result sales() {
        return Result.success(chineseMedicineService.sales());
    }

    @GetMapping("/selectPage/type")
    public Result selectPageType(@RequestParam(defaultValue = "") String name,
                                 @RequestParam Integer typeId,
                                 @RequestParam Integer pageNum,
                                 @RequestParam Integer pageSize) {
        return Result.success(chineseMedicineService.selectPageType(pageNum, pageSize, name,typeId));
    }
}