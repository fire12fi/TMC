package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.springboot.entity.MedicineQualification;
import com.example.springboot.service.MedicineQualificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 中药资质Controller（适配标准Service写法）
 */
@RestController
@RequestMapping("/qualification")
public class MedicineQualificationController {

    @Autowired
    private MedicineQualificationService qualificationService;

    /**
     * 根据中药ID查询资质
     */
    @GetMapping("/getByMedicineId")
    public Map<String, Object> getByMedicineId(Integer medicineId) {
        Map<String, Object> result = new HashMap<>();
        List<MedicineQualification> list = qualificationService.selectByMedicineId(medicineId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    /**
     * 分页查询资质（适配前端：按中药名称 + 资质类型筛选）
     */
    @GetMapping("/selectPage")
    public Map<String, Object> selectPage(Integer pageNum, Integer pageSize, String medicineName, String qualType) {
        Map<String, Object> result = new HashMap<>();
        // 调用修改后的Service方法：参数从medicineId（Integer）改为medicineName（String）
        IPage<MedicineQualification> page = qualificationService.selectPage(pageNum, pageSize, medicineName, qualType);
        result.put("code", 200);
        result.put("data", page);
        return result;
    }

    /**
     * 新增资质（调用重写后的save方法）
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody MedicineQualification qualification) {
        Map<String, Object> result = new HashMap<>();
        boolean save = qualificationService.save(qualification);
        if (save) {
            result.put("code", 200);
            result.put("msg", "新增成功");
        } else {
            result.put("code", 500);
            result.put("msg", "新增失败");
        }
        return result;
    }

    /**
     * 修改资质（复用IService的updateById）
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody MedicineQualification qualification) {
        Map<String, Object> result = new HashMap<>();
        boolean update = qualificationService.updateById(qualification);
        if (update) {
            result.put("code", 200);
            result.put("msg", "修改成功");
        } else {
            result.put("code", 500);
            result.put("msg", "修改失败");
        }
        return result;
    }

    /**
     * 删除资质（复用IService的removeById）
     */
    @DeleteMapping("/delete")
    public Map<String, Object> delete(Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean remove = qualificationService.removeById(id);
        if (remove) {
            result.put("code", 200);
            result.put("msg", "删除成功");
        } else {
            result.put("code", 500);
            result.put("msg", "删除失败");
        }
        return result;
    }
}
